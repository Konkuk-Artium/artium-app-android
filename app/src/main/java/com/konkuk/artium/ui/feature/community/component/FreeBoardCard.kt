package com.konkuk.artium.ui.feature.community.component

/**
 * '자유게시판' 카드 (목업)
 */
//@Composable
//fun FreeBoardCard(
//    modifier: Modifier = Modifier,
//    post1Title: String,
//    post1Like: Int,
//    post1Comment: Int,
//    post2Title: String,
//    post2Like: Int,
//    post2Comment: Int,
//    post3Title: String,
//    post3Like: Int,
//    post3Comment: Int,
//    onArrowClick: () -> Unit = {}
//) {
//    Log.d("FREE_CARD", "FreeBoardCard recomposed! -> $post1Title")
//    // 🔥 인기글 / Q&A와 동일한 EMPTY 체크 추가
//    // val isEmpty = post1Title.isEmpty() && post2Title.isEmpty() && post3Title.isEmpty()
//
//
//    Card(
//        modifier = modifier,
//        shape = RoundedCornerShape(12.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        border = BorderStroke(1.dp, Color(0xFFDDDDDD))
//    ) {
//        Column(modifier = Modifier.padding(vertical = 12.dp)) {
//
//            // --- 헤더 동일 ---
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable { onArrowClick() }
//                    .padding(horizontal = 12.dp, vertical = 4.dp),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_freeboard),
//                        contentDescription = "자유게시판",
//                        modifier = Modifier.size(24.dp)
//                    )
//                    Text(
//                        text = "자유게시판",
//                        style = ArtiumTheme.typography.B_17,
//                        fontWeight = FontWeight.Bold,
//                        color = ArtiumTheme.colors.black,
//                        modifier = Modifier.padding(start = 8.dp)
//                    )
//                }
//                Icon(
//                    painter = painterResource(id = R.drawable.ic_arrow_big_right),
//                    contentDescription = "더보기"
//                )
//            }
//
//            // --- 내부 리스트 ---
//            Spacer(modifier = Modifier.height(14.dp))
////            if (isEmpty) {
////                Text(
////                    "게시글이 없습니다.",
////                    modifier = Modifier.padding(16.dp),
////                    color = Color.Gray
////                )
////            } else {
//            Card(
//                modifier = Modifier
//                    .padding(horizontal = 16.dp)
//                    .heightIn(min = 48.dp),
//                shape = RoundedCornerShape(12.dp),
//                colors = CardDefaults.cardColors(containerColor = Color.White),
//                border = BorderStroke(1.dp, Color(0xFFD0D0D0))
//            ) {
//                PostItemRow(
//                    title = post1Title,
//                    likeCount = post1Like,
//                    commentCount = post1Comment
//                )
//            }
//
//            Spacer(modifier = Modifier.height(14.dp))
//
//            Card(
//                modifier = Modifier
//                    .padding(horizontal = 16.dp)
//                    .heightIn(min = 48.dp),
//                shape = RoundedCornerShape(12.dp),
//                colors = CardDefaults.cardColors(containerColor = Color.White),
//                border = BorderStroke(1.dp, Color(0xFFD0D0D0))
//            ) {
//                PostItemRow(
//                    title = post2Title,
//                    likeCount = post2Like,
//                    commentCount = post2Comment
//                )
//            }
//
//            Spacer(modifier = Modifier.height(14.dp))
//
//            Card(
//                modifier = Modifier
//                    .padding(horizontal = 16.dp)
//                    .heightIn(min = 48.dp),
//                shape = RoundedCornerShape(12.dp),
//                colors = CardDefaults.cardColors(containerColor = Color.White),
//                border = BorderStroke(1.dp, Color(0xFFD0D0D0))
//            ) {
//                PostItemRow(
//                    title = post3Title,
//                    likeCount = post3Like,
//                    commentCount = post3Comment
//                )
//            }
//        }
//    }
//}


//
//@Preview(showBackground = true, backgroundColor = 0xFFF2EDED)
//@Composable
//private fun FreeBoardCardPreview() {
//    ArtiumTheme {
//        FreeBoardCard(
//            post1Title = "오늘 공연 보신 분들 어땠나요?",
//            post1Like = 8,
//            post1Comment = 8,
//            post2Title = "오늘 공연 보신 분들 어땠나요?",
//            post2Like = 8,
//            post2Comment = 8,
//            post3Title = "전시 할인 정보 공유해요 🥳",
//            post3Like = 0,
//            post3Comment = 0,
//            onArrowClick = {}
//        )
//    }
//}