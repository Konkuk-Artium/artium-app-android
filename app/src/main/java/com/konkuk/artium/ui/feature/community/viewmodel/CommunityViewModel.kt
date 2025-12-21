package com.konkuk.artium.ui.feature.community.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.konkuk.artium.data.dto.mapper.toGeneralUiModel
import com.konkuk.artium.data.dto.mapper.toQnaPostUiModel
import com.konkuk.artium.data.dto.mapper.toUiState
import com.konkuk.artium.data.dto.request.CommunityEditRequestDto
import com.konkuk.artium.data.dto.request.CommunityPostRequestDto
import com.konkuk.artium.data.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import javax.inject.Inject

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val repo: CommunityRepository
) : ViewModel() {

    // ----------------------------------------------------
    // 1. 목록 및 대시보드 상태 (CommunityViewModel)
    // ----------------------------------------------------
    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState = _uiState.asStateFlow()
    private var currentPostId: Int = 0

    private val _qnaUiState = MutableStateFlow(QnaListUiState())
    val qnaUiState: StateFlow<QnaListUiState> = _qnaUiState.asStateFlow()

    // ----------------------------------------------------
    // 2. 상세 게시글 상태 (FreeDetailViewModel, QnaDetailViewModel 기능 통합)
    // ----------------------------------------------------
    private val _detail = MutableStateFlow(PostDetailUiState(isLoading = true))
    val detail = _detail.asStateFlow()

    // ----------------------------------------------------
    // 3. 글쓰기 결과 Channel (FreeWriteViewModel, QnaWritingScreen 기능 통합)
    // ----------------------------------------------------
    private val _writeResult = Channel<Int>()
    val writeResult = _writeResult.receiveAsFlow() // QnaWritingScreen에서 사용됨

    private val _updateResult = MutableStateFlow<Int?>(null) // FreeWriteViewModel의 update 성공 ID
    val updateResult = _updateResult.asStateFlow()

    // ----------------------------------------------------
    // 4. 자유 게시판 목록 상태 (FreeViewModel 기능 통합)
    // ----------------------------------------------------
    private val _freePosts = MutableStateFlow<List<CommunityItemUiModel>>(emptyList())
    val freePosts: StateFlow<List<CommunityItemUiModel>> = _freePosts.asStateFlow()
    /** ❤️ 좋아요 토글 (UI에서만 반영) */
    fun toggleLike(postId: Int) {
        // _freePosts 는 MutableStateFlow<List<CommunityItemUiModel>>
        _freePosts.update { currentList ->
            // map을 써서 "새로운 리스트"로 교체해줘야
            // Compose가 "아 상태 바뀌었네?" 하고 다시 그림
            currentList.map { post ->
                if (post.id == postId) {
                    // null이면 0으로 시작하게 처리
                    val currentLike = post.likeCount ?: 0

                    // copy() : data class에서 일부 필드만 바꿔서 "새 객체" 만드는 문법
                    post.copy(likeCount = currentLike + 1)
                } else {
                    // 다른 게시글은 그대로 유지
                    post
                }
            }
        }
    }

    // ----------------------------------------------------
    // 5. 데이터 로딩 및 작성 로직
    // ----------------------------------------------------
    fun generatePreviewText(title: String): String {
        return when {
            title.length > 15 -> title.take(15) + "..."
            else -> title
        }
    }

    fun loadExploreArchives() {
        viewModelScope.launch {
            try {
                val items = repo.getExploreArchives()
                Log.d("EXPLORE_DEBUG", "items = $items")

                _uiState.update {
                    it.copy(exploreList = items)
                }

            } catch (e: Exception) {
                Log.e("EXPLORE_DEBUG", "Error: ${e.message}")
            }
        }
    }

    fun loadDashboard() {
        viewModelScope.launch {


            _uiState.update { it.copy(isLoading = true, error = null) }

            runCatching {

                // ① repo.getList(): List<CommunityItemDto>
                val allPosts = repo.getList()
                allPosts.forEach {
                    Log.d("CATEGORY_DEBUG", "id=${it.id}, category='${it.category}'")
                    Log.d("DATE_DEBUG", "id=${it.id}, created_at='${it.created_at}'")
                }
                //인기글
                val popularList = allPosts
                    .filter { it.category == "자유게시판" }
                    .sortedByDescending { it.like_count ?: 0 }
                    .take(2)
                    .map {
                        DashboardItemUiModel(
                            id = it.id ?: 0,
                            title = it.title.orEmpty(),
                            commentCount = it.comment_count ?: 0,
                            likeCount = it.like_count ?: 0
                        )
                    }



                // ③ Q&A 최신 2개
                val qnaList = allPosts
                    .filter { it.category == "Q&A" }
                    .sortedByDescending { it.created_at }
                    .take(2)
                    .map {
                        DashboardItemUiModel(
                            id = it.id ?: 0,
                            title = it.title.orEmpty(),
                            commentCount = it.comment_count ?: 0,
                            likeCount = null // Q&A는 좋아요 없음
                        )
                    }


                // ④ 자유게시판 최신 3개
                val freeList = allPosts
                    .filter { it.category == "자유게시판" }
                    .sortedByDescending {
                        try {
                            ZonedDateTime.parse(it.created_at).toInstant().toEpochMilli()
                        } catch (e: Exception) {
                            0L // 파싱 실패 시 가장 뒤로 감
                        }
                    }
                    .take(3)
                    .map {
                        Log.d(
                            "FREE_DEBUG_SORT",
                            "id=${it.id}, like=${it.like_count}, title=${it.title}"
                        )
                        DashboardItemUiModel(
                            id = it.id ?: 0,
                            title = it.title.orEmpty(),
                            commentCount = it.comment_count ?: 0,
                            likeCount = it.like_count ?: 0
                        )
                    }






                // ⑤ 상태 반영
                _uiState.update {
                    it.copy(
                        popularList = popularList,
                        qnaList = qnaList,
                        freeList = freeList,
                        isLoading = false
                    )
                }

            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        error = e.message ?: "대시보드 생성 실패",
                        isLoading = false
                    )
                }
            }
        }
    }


    /** 🌐 일반 목록 로드 (CommunityViewModel) */
    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                repo.getList()
            }.onSuccess { list ->
                _uiState.value = _uiState.value.copy(
                    posts = list.map { it.toGeneralUiModel() },
                    isLoading = false
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "목록 로딩 오류",
                    isLoading = false
                )
            }
        }
    }

    /** 🙋 Q&A 목록 로드 및 상태 업데이트 (CommunityViewModel) */
    fun loadQnaList() {
        viewModelScope.launch {
            _qnaUiState.update { it.copy(isLoading = true, error = null) }
            Log.d("QNA_LOAD_DEBUG", "--- QNA 로딩 함수 호출됨 ---")
            try {
                val response = repo.getQnaList()
                Log.d("QNA_LOAD_DEBUG", "API 응답 성공: ...")
                val listData = response.list
                val actualSize = listData.size
                Log.d("QNA_LOAD_DEBUG", "API 응답 수신 완료. 항목 수: $actualSize")

                val uiModels = listData.map { it.toQnaPostUiModel() }

                _qnaUiState.update { it.copy(isLoading = false, posts = uiModels) }

            } catch (e: Exception) {
                Log.e("QNA_LIST_LOAD", "Failed to load QnA list", e)
                _qnaUiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "알 수 없는 오류 발생"
                    )
                }
            }
        }
    }

    /** 🌐 자유게시판 목록 로드 (FreeViewModel 기능 통합) */
    fun loadFreeList() {
        viewModelScope.launch {
            val result = repo.getList()
            val freeList = result
                .filter { it.category == "자유게시판" }
                .map {
                    DashboardItemUiModel(
                        id = it.id ?: 0,
                        title = it.title.orEmpty(),
                        commentCount = it.comment_count ?: 0,
                        likeCount = it.like_count ?: 0
                    )
                }

            _uiState.update {
                it.copy(freeList = freeList)
            }

        }
    }

    fun loadFreeListFull() {
        viewModelScope.launch {
            runCatching {
                repo.getFreeList(1, 20).list // API에서 자유게시판만 가져옴
            }.onSuccess { list ->
                _freePosts.value = list.map { it.toGeneralUiModel() }  // CommunityItemUiModel로 변환
            }.onFailure {
                _freePosts.value = emptyList()
            }
        }
    }

    /** ✍️ 게시글 작성 (통합) - FIX: 콜백 시그니처 재정의 및 로직 완성 */
    fun writePost(
        title: String,
        content: String,
        category: String,
        onSuccess: (postId: Int) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val currentToken =
                repo.getTokenManager().getAccessToken() // TokenManager는 Repository에서 접근 가능하다고 가정
            Log.d("TOKEN_CHECK", "Attempting POST with Token: ${currentToken?.take(10)}...")

            Log.d("WRITE_DEBUG", "Category: $category, Title: $title")
            runCatching {
                val requestDto = CommunityPostRequestDto(title, content, category)
                val resultDto = repo.write(requestDto) // API 호출

                val newPostId = resultDto.id ?: 0
                if (newPostId == 0) throw IllegalStateException("Server did not return a post ID.")

                // 1. 목록 갱신
                when (category) {
                    "Q&A" -> loadQnaList()
                    "자유게시판" -> loadFreeList()
                }

                // 2. UI에 성공 ID 전달
                onSuccess(newPostId)

            }.onFailure { e ->
                Log.e("WRITE_DEBUG", "API FAILED! Exception: ${e.message}", e)
                onError(e.message ?: "글 작성에 실패했습니다.")
            }
        }
    }

    /** 🔄 게시글 수정 (FreeWriteViewModel 기능 통합) */
    fun updatePost(
        postId: Int,
        title: String,
        content: String,
        category: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        try {
            val body = CommunityEditRequestDto(title, content, category)
            repo.update(postId, body)
            onSuccess()
        } catch (e: Exception) {
            onError(e.message ?: "알 수 없는 오류")
        }
    }


    /** 🔍 상세 조회 (FreeDetailViewModel 기능 통합) */
    fun loadDetail(postId: Int) {
        currentPostId = postId
        viewModelScope.launch {
            // 1. 현재 사용자 ID를 Repo/TokenManager 등에서 가져와야 합니다.
            val currentUserId = repo.getTokenManager().getUserId() ?: ""

            Log.d("DETAIL_FAIL_CHECK", "Attempting load for ID: $postId")

            runCatching {
                // 1. API 호출
                val dto = repo.getDetail(postId) // Returns CommunityDetailResponseDto
                Log.d(
                    "CHECK_USER_ID",
                    "Server user_id = ${dto.user_id}, Native userId = $currentUserId"
                )

                Log.d("DETAIL_TIME_DEBUG", "DTO createdAt: ${dto.created_at}")
                // 2. DTO를 UI State로 변환 (This is the final output of the runCatching block)
                dto.toUiState(currentUserId)
            }
                .onSuccess { uiStateModel ->
                    Log.d("DETAIL_FAIL_CHECK", "API & Mapping Success for ID: $postId")
                    _detail.value = uiStateModel
                }
                .onFailure { e ->
                    Log.e("DETAIL_FAIL_CHECK", "API/Mapping FAILED! Exception: ${e.message}", e)
                    _detail.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "상세 조회 실패 (데이터 처리 오류)"
                        )
                    }
                }
        }
    }
// 게시글 삭제
    fun deletePost(
        postId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            runCatching {
                repo.delete(postId)
            }.onSuccess {
                onSuccess()
            }.onFailure { e ->
                onError(e.message ?: "게시글 삭제 실패")
            }
        }
    }

    /** 💬 댓글 작성 후 상세 게시글 새로고침 (최종 확인) */
    fun writeComment(postId: Int, content: String) {
        Log.d("COMMENT_CALL", "--- writeComment 호출됨 --- ID: $postId, Content: $content") // 💡 [추가]

        if (content.isBlank()) {
            Log.w("COMMENT_CALL", "댓글 내용이 비어있습니다. 요청 중단.")
            return
        }

        viewModelScope.launch {

            val currentToken = repo.getTokenManager().getAccessToken()
            Log.d("AUTH_DEBUG", "Token used for comment: ${currentToken?.take(10)}...")

            runCatching {
                // postId와 content를 Repository에 전달
                repo.writeComment(postId.toLong(), content)
            }
                .onSuccess {
                    // 댓글 작성 성공 시, 상세 화면 새로고침으로 목록 갱신
                    loadDetail(postId)
                }
                .onFailure { e ->
                    Log.e("COMMENT_WRITE", "댓글 작성 실패", e)
                    // TODO: UI에 에러를 알리는 로직 추가
                }
        }
    }

    /** 🗑️ 댓글 삭제 후 상세 게시글 새로고침 */
    fun deleteComment(commentId: Int) {
        Log.d("COMMENT_DELETE", "삭제 요청: commentId=$commentId")
        if (currentPostId == 0) {
            Log.e("COMMENT_DELETE", "게시글 ID가 유효하지 않습니다.")
            return
        }

        viewModelScope.launch {
            runCatching {
                repo.deleteComment(commentId.toLong())
            }.onSuccess {
                loadDetail(currentPostId) // 🔥 삭제 후 갱신
            }.onFailure {
                Log.e("COMMENT_DELETE", "댓글 삭제 실패", it)
            }
        }
    }
}