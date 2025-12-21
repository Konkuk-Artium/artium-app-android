package com.konkuk.artium.navigation

sealed class Route(val path: String) {

    data object WebSignIn : Route("signin")
    data object WebSignUp : Route("signup")
    data object WebTicket : Route("tickets") // 혹은 ticket
    data object WebMyPage : Route("mypage")
    object Archive : Route("archive_route")

    object MyViewedWorks : Route("my_viewed_works_route")

    // -----------------------------
    //   글쓰기 / 수정 분리된 WritingArtwork
    // -----------------------------
    object WritingArtwork : Route("writing-artwork?workId={workId}") {
        const val base = "writing-artwork"
        fun createWriteRoute() = "writing-artwork?workId=-1"
        fun createEditRoute(id: Int) = "writing-artwork?workId=$id"
    }
    // -----------------------------
    //   상세 조회
    // -----------------------------
    object MyArtworkDetail : Route("artwork_detail_route/{workId}") {
        fun createRoute(workId: Int) = "artwork_detail_route/$workId"
    }

    object Community : Route("community_route")

    // 이름 변경: Ticket -> Payment (결제 화면용)
    object Payment : Route("payment_route/{title}/{price}") {
        fun createRoute(title: String, price: Int): String {
            return "payment_route/$title/$price"
        }
    }
    object Setting : Route("setting_route")
}



sealed class CommunityRoute(val route: String) {

    object CommunityDetail : CommunityRoute("community/{id}") {
        fun createRoute(postId: Int) = "community/$postId"
    }
    object QnaList : CommunityRoute("community/qna/list")

    object QnaWrite : CommunityRoute("community/qna/write")

    object FreeList : CommunityRoute("community/free/list")

    object FreeWrite : CommunityRoute("community/free/write")
}
