package com.konkuk.artium.ui.feature.archive.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konkuk.artium.data.dto.mapper.toUiModel
import com.konkuk.artium.data.dto.request.ArchiveRequestDto
import com.konkuk.artium.data.dto.response.RecentArtworkItemDto
import com.konkuk.artium.data.repository.ArchiveRepository
import com.konkuk.artium.ui.feature.archive.screen.Work
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 🔥 아카이브 전체 기능을 한 ViewModel에서 관리한다.
 *  - 아카이브 목록 조회
 *  - 상세 조회
 *  - 글쓰기
 *  - 수정
 *  - selectableWorks 조회
 *  - 입력 상태 관리
 *
 *  화면별로 ViewModel을 나누지 않고 ArchiveViewModel 하나로 통일하여
 *  상태 관리와 화면 전환을 더 단순하고 명확하게 한다.
 */
@HiltViewModel
class ArchiveViewModel @Inject constructor(
    private val repository: ArchiveRepository
) : ViewModel() {

    private suspend fun ensureSelectableWorksLoaded() {
        if (_uiState.value.selectableWorks.isEmpty()) {
            val dtoList = repository.getSelectableWorks()
            val uiList = dtoList.map { it.toUiModel() }
            _uiState.update { it.copy(selectableWorks = uiList) }
        }
    }


    // 전체 화면에서 공유되는 단일 UiState
    private val _uiState = MutableStateFlow(ArchiveUiState())
    val uiState: StateFlow<ArchiveUiState> = _uiState.asStateFlow()

    // 현재 수정 중인 작품 ID (새 글은 -1)
    private var editingWorkId: Int = -1

    // 로컬 캐시
    private val recentLocal = mutableListOf<RecentWorkItem>()
    private val myWorksLocal = mutableListOf<MyWorkItem>()

    private val _allViewedWorks = MutableStateFlow<List<Work>>(emptyList())
    val allViewedWorks: StateFlow<List<Work>> = _allViewedWorks


    // 🟦 전체 목록 다시 로드 (삭제 후 갱신용)
    fun loadAllViewedWorks() {
        viewModelScope.launch {
            runCatching { repository.getAllViewedDiaries() }
                .onSuccess { items ->
                    _allViewedWorks.value = items.map { dto ->
                        Work(
                            id = dto.diaryId,
                            title = dto.title,
                            thumbnailUrl = dto.thumbnail
                        )
                    }
                }
                .onFailure { it.printStackTrace() }
        }
    }


    fun loadSelectableWorksFromWeb(works: List<SelectableWorkItemUiModel>) {
        Log.d("ARCHIVE_VM", "웹에서 받은 작품 리스트: $works")
        _uiState.update {
            it.copy(selectableWorks = works)
        }
    }

    // ------------------------------------------------------------
    // 🔹 1) 아카이브 목록 불러오기
    // ------------------------------------------------------------
//    fun loadArchiveList() {
//        viewModelScope.launch {
//            // 로딩 시작
//            _uiState.update { it.copy(isLoading = true, error = null) }
//
//            try {
//                val list = repository.getArchiveList()
//
//                _uiState.update {
//                    it.copy(
//                        recentWorks = list.map { dto -> dto.toRecentWorkItem() },
//                        myWorks = list.map { dto -> dto.toMyWorkItem() },
//                        isLoading = false
//                    )
//                }
//            } catch (e: Exception) {
//                _uiState.update {
//                    it.copy(isLoading = false, error = e.message ?: "목록 로드 실패")
//                }
//            }
//        }
//    }

    // /archive/main → loadArchiveMain()
    fun loadArchiveMain() {
        viewModelScope.launch {

            val recent: List<RecentArtworkItemDto> = repository.getArchiveMain()

            _uiState.update {
                it.copy(
                    recentWorks = recent.map { item ->
                        RecentWorkItem(
                            id = item.productId.toLong(),
                            title = item.title,
                            imageUrl = item.thumbnailUrl,
                            rating = 0f
                        )
                    }
                )
            }
        }
    }


    // /archive/my → loadMyArtworks()
    fun loadMyArtworks() {
        viewModelScope.launch {
            val data = repository.getMyArtworks(page = 1, limit = 3)

            _uiState.update {
                it.copy(
                    myWorks = data.items.map { item ->
                        MyWorkItem(
                            id = item.id.toLong(),
                            title = item.title,
                            thumbnailUrl = item.thumbnailUrl,
                            date = item.viewDate.substringBefore("T").replace("-", ".")
                        )
                    }
                )
            }
        }
    }


    // ------------------------------------------------------------
    // 🔹 2) 상세 조회
    // ------------------------------------------------------------
    fun loadDetail(id: Int) {
        viewModelScope.launch {
            val response = repository.getArchiveDetail(id)   // ← 이미 dto 반환 O
            val dto = response  // dto 바로 사용
            Log.e("DETAIL_CHECK", "dto.product = ${dto.product}")
            Log.e("DETAIL_CHECK", "dto.product?.thumbnail = ${dto.product?.thumbnail}")
            Log.e("DETAIL_CHECK", "dto.images = ${dto.images}")
            _uiState.update {
                it.copy(
                    detail = MyArtworkDetailUiState(
                        id = dto.id ?: 0L,
                        title = dto.title.orEmpty(),
                        content = dto.content.orEmpty(),
                        viewDate = dto.view_date.orEmpty(),
                        rating = dto.rating?.toFloat() ?: 0f,
                        images = dto.images?.mapNotNull { it.img_url } ?: emptyList(),
                        thumbnail = dto.product?.thumbnail.orEmpty()
                    )
                )
            }
        }
    }




    fun setSelectedProduct(productId: Int) {
        val work = _uiState.value.selectableWorks.find { it.id == productId }
        if (work != null) {
            _uiState.update {
                it.copy(
                    writingSelectedWorkId = work.id.toLong(),
                    writingSelectedWorkTitle = work.title,
                    writingSelectedViewDate = work.viewDate,
                    writingSelectedThumbnailUrl = work.thumbnailUrl // ISO 그대로 저장
                )
            }
        }
    }


    // ------------------------------------------------------------
    // 🔹 3) selectable works 불러오기 (글쓰기/수정 공통)
    // ------------------------------------------------------------
    fun loadSelectableWorks() {
        // WebView에서 먼저 전달받은 경우 → 서버 호출 X
        if (_uiState.value.selectableWorks.isNotEmpty()) {
            Log.d("ARCHIVE_VM", "웹에서 받은 selectableWorks 사용 — API 호출 스킵")
            return
        }

        viewModelScope.launch {
            try {
                val dtoList = repository.getSelectableWorks()
                val uiList = dtoList.map { it.toUiModel() }

                _uiState.update {
                    it.copy(selectableWorks = uiList)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }


    // ------------------------------------------------------------
    // 🔹 4) 글쓰기 / 수정 화면 진입 시 초기값 세팅
    // ------------------------------------------------------------
    fun enterWritingMode(workId: Int?) {
        editingWorkId = workId ?: -1
        _uiState.update { it.copy(editingWorkId = editingWorkId) }

        viewModelScope.launch {

            // 1) selectableWorks를 반드시 먼저 로드 (await 보장)
            ensureSelectableWorksLoaded()

            // 2) 신규 작성 모드
            if (editingWorkId == -1) {
                _uiState.update {
                    it.copy(
                        writingTitle = "",
                        writingReview = "",
                        writingRating = 0f,
                        writingSelectedWorkId = null,
                        writingSelectedWorkTitle = "작품 선택",
                        writingSelectedViewDate = "날짜 선택",
                        writingSelectedThumbnailUrl = "",
                        writingIsPublic = true
                    )
                }
                return@launch
            }

            // 🔥 3) 수정 모드 — 이제야 상세 조회 실행
            val dto = repository.getArchiveDetail(editingWorkId)

            val productTitle = dto.product?.title ?: ""
            val productThumbnail = dto.product?.thumbnail ?: ""
            val viewDate = dto.view_date?.substringBefore("T")?.replace("-", ".") ?: ""

            _uiState.update {
                it.copy(
                    writingTitle = dto.title.orEmpty(),
                    writingReview = dto.content.orEmpty(),
                    writingRating = dto.rating?.toFloat() ?: 0f,
                    writingSelectedWorkId = dto.product_id,
                    writingSelectedWorkTitle = productTitle,
                    writingSelectedThumbnailUrl = productThumbnail,
                    writingSelectedViewDate = viewDate,
                    writingIsPublic = dto.is_public ?: true
                )
            }
        }
    }



    // ------------------------------------------------------------
    // 🔹 5) 입력값 변경 처리
    // ------------------------------------------------------------
    fun onTitleChange(value: String) {
        _uiState.update { it.copy(writingTitle = value) }
    }

    fun onReviewChange(value: String) {
        _uiState.update { it.copy(writingReview = value) }
    }

    fun onRatingChange(value: Float) {
        _uiState.update { it.copy(writingRating = value) }
    }

    fun onPublicToggle(isPublic: Boolean) {
        _uiState.update { it.copy(writingIsPublic = isPublic) }
    }

    fun onWorkSelected(id: Long, title: String, date: String, thumbnail: String) {
        _uiState.update {
            it.copy(
                writingSelectedWorkId = id,
                writingSelectedWorkTitle = title,
                writingSelectedViewDate = date,
                writingSelectedThumbnailUrl = thumbnail
            )
        }
    }


    // ------------------------------------------------------------
    // 🔹 6) 글 저장 or 수정
    // ------------------------------------------------------------
    fun saveArtwork(onSuccess: (Int) -> Unit) {
        val s = _uiState.value

        Log.d("SAVE_FLOW", "🟠 saveArtwork() entered")
        Log.d("WRITE", "Selected productId = ${s.writingSelectedWorkId}")
        Log.d("WRITE", "Selected productTitle = ${s.writingSelectedWorkTitle}")
        Log.d("WRITE", "Selected viewDate = ${s.writingSelectedViewDate}")

        // 필수 입력 검증
        if (s.writingSelectedWorkId == null || s.writingTitle.isBlank()) {
            Log.e("SAVE_FLOW", "❌ writingSelectedWorkId or title is null")
            _uiState.update { it.copy(error = "작품과 제목을 입력해주세요.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(writingIsSaving = true) }

            try {
                Log.d("SAVE_FLOW", "🟡 Building ArchiveRequestDto...")

                val dto = ArchiveRequestDto(
                    productId = s.writingSelectedWorkId!!,
                    title = s.writingTitle,
                    content = s.writingReview,
                    viewDate = convertToIsoDate(s.writingSelectedViewDate),
                    rating = s.writingRating.toInt(),
                    isPublic = s.writingIsPublic,
                    images = emptyList()
                )

                Log.d("SAVE_FLOW", "🟡 DTO built = $dto")
                Log.d("SAVE_FLOW", "🟡 editingWorkId = $editingWorkId")

                val result =
                    if (editingWorkId == -1) {
                        Log.d("SAVE_FLOW", "🟢 Calling repository.postArchive()")
                        repository.postArchive(dto)
                    } else {
                        Log.d("SAVE_FLOW", "🟢 Calling repository.updateArchive()")
                        repository.updateArchive(editingWorkId, dto)
                    }

                Log.d("SAVE_FLOW", "🟣 repository call completed → result: $result")

                _uiState.update { it.copy(writingIsSaving = false) }

                val id = result.id ?: throw IllegalStateException("Server returned null id")

                // ------------------------------------------------------
                // 로컬 캐시는 '서버 result' 기반으로 딱 한 번 업데이트
                // ------------------------------------------------------
                // id는 위에서 뽑아둔 아카이브 ID (result.id) 씀
                val myItem = MyWorkItem(
                    id = id.toLong(), // 아카이브 ID
                    title = result.title.orEmpty(),
                    thumbnailUrl = result.images
                        ?.firstOrNull()
                        ?.img_url
                        .orEmpty(),
                    date = result.view_date
                        ?.substringBefore("T")
                        ?.replace("-", ".")
                        ?: "",
                    rating = result.rating?.toFloat() ?: 0f
                )

// 최근 본 작품은 product_id 기준
                val recentItem = RecentWorkItem(
                    id = (result.product_id ?: 0L),
                    title = result.title.orEmpty(),
                    imageUrl = result.images
                        ?.firstOrNull()
                        ?.img_url
                        .orEmpty(),
                    rating = result.rating?.toFloat() ?: 0f
                )


                myWorksLocal.add(0, myItem)              // 최신순
                recentLocal.add(0, recentItem)

// UIState 즉시 반영
                _uiState.update {
                    it.copy(
                        myWorks = myWorksLocal.toList(),
                        recentWorks = recentLocal.toList()
                    )
                }


                // ---------------------------------------------
                // ② 상세 화면 이동 위한 onSuccess 호출
                // ---------------------------------------------
                Log.d("SAVE_FLOW", "🟢 Calling onSuccess(newId=$id)")
                onSuccess(id.toInt())

            } catch (e: Exception) {
                Log.e("SAVE_FLOW", "🔥 ERROR in saveArtwork(): ${e.message}", e)
                _uiState.update {
                    it.copy(writingIsSaving = false, error = e.message ?: "저장 실패")
                }
            }
        }
    }

    // 🟥 삭제 기능 추가
    fun deleteDiary(id: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            runCatching { repository.deleteDiary(id) }
                .onSuccess { res ->
                    if (res.success) {
                        loadAllViewedWorks()
                        onSuccess()
                    }
                }
                .onFailure { it.printStackTrace() }
        }
    }


    // 날짜 포맷 변환: UI → 서버 ISO 8601
    private fun convertToIsoDate(date: String): String {
        if (date.contains("선택")) return ""
        return date.replace(".", "-") + "T00:00:00Z"
    }
}

