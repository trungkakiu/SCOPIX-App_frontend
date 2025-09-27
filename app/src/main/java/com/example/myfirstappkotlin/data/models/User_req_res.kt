package com.example.myfirstappkotlin.data.models

import ComicsModel

data class LoginResponse(
    val RM: String,
    val RC: Int,
    val RD: Info
)

data class Info(
    val Token: String,
    val User: UserInfo
)

data class ComicResopone(
    val RM: String,
    val RC: Int,
    val RD: List<ComicsModel>
)

data class AvatarFrame(
    val id: Int,
    val framename: String,
    val url: String,
    val price: Int
)


data class onwnerframe(
    val id: Int,
    val UserID: Int,
    val FrameID: Int,
    val IsUsed : Boolean,
    val avatarFrame: AvatarFrame
)


data class Chapter(
    val id: Int,
    val chapter_number: String,
    val title: String
)



data class UserHis (
    val ChapterNumber: Int,
    val liked: Boolean,
    val saved: Boolean,
)

data class Cate(
    val id: Int,
    val category_name: String,
)

data class UserComent(
    val id: Int,
    val name: String,
    val avatar: String,
    val ownedFrames: List<onwnerframe>?

)


data class parentdata(
    val id: Int,
    val comicId: String,
    val userId: Int,
    val user: UserComent,
)

data class Comment(
    val id: Int,
    var content: String,
    val userId: Int,
    val createdAt:  String?,
    val user: UserComent,
    val parent: parentdata?,
    var replies: MutableList<Comment>? = null
)


data class Frame(
    val id: Int,
    val price: Int,
    val framename: String,
    val url: String
)

data class FramelistRS(
    val RM: String,
    val RC: Int,
    val RD: List<Frame>?
)

data class byFrameRD(
    var coin: Int,
    var frames: List<UserFrame>
)

data class byFrameRS(
    val RM: String,
    val RC: Int,
    val RD: byFrameRD?
)

data class ActiveCouponRS(
    val RM: String,
    val RC: Int,
    val RD: Int?
)


data class deleteCommentres(
    val RM: String,
    val RC: Int,
    val RD: MutableList<Comment>? = null
)

data class fectComic(
    val id: Int,
    var view: Int,
    var like: Int ?,
    val chapters: List<Chapter>,
    val rate: Int,
    val title: String,
    val categories: List<Cate>,
    val description: String,
    val cover_url: String,
    val options: String,
    var liked: Int,
    var saved: Boolean,
    val readinghistory: UserHis?,
    val AuthorInfo: Author,
    var userlike: Boolean,
    var userSave: Boolean,
    var comments:  MutableList<Comment>? = null
)

data class fectComicResponse(
    val RM: String,
    val RC: Int,
    val RD: fectComic?
)

data class img(
    val id: Int,
    val order: Int,
    val image_url: String
)


data class chapterRseponse (
    val RM: String,
    val RC: Int,
    val RD: chapterinfo?
)

data class basicRs (
    val RM: String,
    val RC: Int
)

data class EditCommentRequest(
    val content: String
)

data class oldPassValidateRQ(
    val UserID: Int,
    val oldPass: String
)

data class codeValidateRQ(
    val UserID: Int,
    val resetCode: String,
    val newPass: String
)

data class rscomment (
    val id: Int,
    val userId: Int,
    val time: String
)
data class ComentPostRS (
    val RM: String,
    val RC: Int,
    val RD: rscomment?
)

data class FecthCoinRQ(
    val UserID: Int
)

data class coinRS(
    val id: Int,
    val amount: Int,
    val type: String,
    val status: String,
    val createdAt: String?,
    val content: String
)

data class FetchCoinRS(
    val RM: String,
    val RC: Int,
    val RD: List<coinRS>?
)

data class ComentPostRQ(
    val UserID: Int,
    val ComicID: Int,
    val ParentID: Int,
    val content: String
)

data class EditComentRQ(
    val UserID: Int,
    val CommentID: Int,
    val content: String
)

data class ComentChapterPostRQ(
    val UserID: Int,
    val ComicID: Int,
    val ChapterID: Int,
    val ParentID: Int,
    val content: String
)

data class ReplyContent(
    val Content: String
)

data class buyFrameBody(
    val UserID: Int,
    val FrameID: Int
)

data class LikeAction(
    val RM: String ?,
    val RC: Int ?,
    val RD: Int
)

data class SaveAction(
    val RM: String ?,
    val RC: Int ?,
)

class userReadingHis (
    val liked: Boolean,
    val saved: Boolean,
    val UserID: Int,
    val ComicID: Int,
    val ChapterID: Int,
    val ChapterNumber: Int
)

data class SetDefaultFrameRequest(
    val UserID: Int,
    val FrameID: Int
)

data class activeCouponRequest(
    val userId: Int,
    val code: String
)