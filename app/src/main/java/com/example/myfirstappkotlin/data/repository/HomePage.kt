import android.content.Context
import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstappkotlin.data.models.ActiveCouponRS
import com.example.myfirstappkotlin.data.models.AllComicByCate
import com.example.myfirstappkotlin.data.models.ComentChapterPostRQ
import com.example.myfirstappkotlin.data.models.ComentPostRQ
import com.example.myfirstappkotlin.data.models.ComentPostRS
import com.example.myfirstappkotlin.data.models.EditComentRQ
import com.example.myfirstappkotlin.data.models.EditCommentRequest
import com.example.myfirstappkotlin.data.models.FramelistRS
import com.example.myfirstappkotlin.data.models.LikeAction
import com.example.myfirstappkotlin.data.models.ReplyContent
import com.example.myfirstappkotlin.data.models.SaveAction
import com.example.myfirstappkotlin.data.models.SetDefaultFrameRequest
import com.example.myfirstappkotlin.data.models.activeCouponRequest
import com.example.myfirstappkotlin.data.models.basicRs
import com.example.myfirstappkotlin.data.models.buyFrameBody
import com.example.myfirstappkotlin.data.models.byFrameRS
import com.example.myfirstappkotlin.data.models.chapterinfo
import com.example.myfirstappkotlin.data.models.chapterRseponse
import com.example.myfirstappkotlin.data.models.deleteCommentres
import com.example.myfirstappkotlin.data.models.fectComic
import com.example.myfirstappkotlin.data.models.fectComicResponse
import com.example.myfirstappkotlin.data.models.userReadingHis
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


class HomePage : ViewModel() {
    data class Rs(
        val RM: String,
        val RC: Int,
        val RD: List<ComicsModel>
    )

    val user = SessionManager?.currentUser

    fun loadComics(
        context: Context,
        snackbarHostState: SnackbarHostState,
        onComplete: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                val all = async { getAllComicsSuspend() }
                val new = async { getComicbySuspend("New") }
                val recom = async { getComicbySuspend("Recoment") }
                val update = async { getComicbySuspend("NewUpdate") }
                val comp = async { getComicbySuspend("Complate") }
                val cate = async { getAllComicByCateSuspend() }

                val resultAll = all.await()
                ComicSessionManager.allComics.value = resultAll.RD
                if (resultAll.RC != 200) snackbarHostState.showSnackbar(resultAll.RM)

                ComicSessionManager.newComics.value = new.await().RD
                ComicSessionManager.recomendedComics.value = recom.await().RD
                ComicSessionManager.newupdatedComics.value = update.await().RD
                ComicSessionManager.completedComics.value = comp.await().RD
                ComicSessionManager.comicByCate.value = cate.await().RD

                val session = ReadingComicSession()
                session.setComicSession(context, ComicSessionManager)

            } catch (e: Exception) {
                Log.e("HomePage", "Lỗi khi tải dữ liệu", e)
            } finally {
                onComplete?.invoke()
            }
        }
    }

    suspend fun getAllComicsSuspend(): Rs {
        return try {
            val res = ApiClient.instance.getTopComics()
            val body = res.body()
            if (body != null) {
                Log.d("getAllComicsSuspend", "Call getAllComicsSuspend")
                Rs(body.RM, body.RC, body.RD)
            } else {
                Rs("can't call api", 405, emptyList())
            }
        } catch (e: Exception) {
            Log.e("DEBUG_LOGIN", "Lỗi trong getAllComicsSuspend", e)
            Rs("server error", 500, emptyList())
        }
    }

    suspend fun fectChapterByID(comicID: String, chapterNumber: Int): chapterRseponse {
        return try {
            val res = ApiClient.instance.fectChapterByID( user?.id ?: 0 , comicID, chapterNumber)
            val body = res.body()
            if (body != null) {
                Log.d("fectChapterByID", "fectChapterByID")
                return chapterRseponse(body.RM, body.RC, body.RD)
                } else {
                return chapterRseponse("can't call api", 405, null)
            }
        } catch (e: Exception) {
            Log.e("DEBUG_COMIC", "Lỗi trong fectComic", e)
            return chapterRseponse("server error", 500, null)
        }

    }

    suspend fun createNewUserHis(comicID: String, userID: String, ChapterID: Int): basicRs {
        return try {
            val newRed = userReadingHis(
                liked = false,
                UserID = userID.toInt(),
                saved = false,
                ComicID = comicID.toInt(),
                ChapterID = ChapterID,
                ChapterNumber = 0
            )
            val res = ApiClient.instance.newReading(newRed)
            val body = res.body()
            if(body != null){
                return basicRs(body.RM, body.RC)
            }else{
                return basicRs("can't call api", 405)
            }
        }catch (e: Exception){
            Log.e("DEBUG_LOGIN", "Lỗi trong createNewUserHis", e)
            basicRs("server error", 500)
        }
    }

    suspend fun fectComic(comicID: String, UserID: String): fectComicResponse {
        return try {
            val res = ApiClient.instance.getComicByID(comicID, UserID)
            val body = res.body()
            if (body != null) {
                Log.d("Comic_info: ", "Call Comic_info ")
                fectComicResponse(body.RM, body.RC, body.RD)
            } else {
                fectComicResponse("can't call api", 405, null)
            }
        } catch (e: Exception) {
            Log.e("DEBUG_COMIC", "Lỗi trong fectComic", e)
            fectComicResponse("server error", 500, null)
        }
    }

    suspend fun getComicbySuspend(otp: String): Rs {
        return try {
            val res = ApiClient.instance.getComicby(otp)
            val body = res.body()

            if (body != null) {
                Log.d("getComicbySuspend", "Call getComicbySuspend")
                Rs(body.RM, body.RC, body.RD)
            } else {
                Rs("can't call api", 405, emptyList())
            }
        } catch (e: Exception) {
            Log.e("DEBUG_COMIC", "Lỗi trong getComicby", e)
            Rs("server error", 500, emptyList())
        }
    }

    suspend fun getAllComicByCateSuspend(): AllComicByCate {
        return try {
            val res = ApiClient.instance.getAllComicByCate()
            val body = res.body()
            if (body != null) {
                Log.d("getAllComicByCate", "call getAllComicByCate")
                AllComicByCate(body.RM, body.RC, body.RD)
            } else {
                AllComicByCate("can't call api", 405, emptyList())
            }
        } catch (e: Exception) {
            Log.e("getAllComicByCate", "Lỗi trong getAllComicByCate", e)
            AllComicByCate("server error", 500, emptyList())
        }
    }

    suspend fun UserlikecomicAction(UserID: Int, ComicID: String): LikeAction {
        return try {
            val res = ApiClient.instance.UserlikecomicAction(ComicID, UserID )
            val body = res.body()
            if (body != null) {
                Log.d("UserlikecomicAction", "call UserlikecomicAction")
                LikeAction(body.RM, body?.RC, body?.RD ?: 1)
            } else {
                LikeAction("can't call api", 405, body?.RD ?: 1)
            }
        }catch (e: Exception){
            Log.e("UserlikecomicAction", "Lỗi trong UserlikecomicAction", e)
            LikeAction("server error", 500, 0)
        }
    }

    suspend fun UserSavecomicAction(UserID: Int, ComicID: String): SaveAction {
        return try {
            Log.d("input",
                "UserID: $UserID, ComicID: $ComicID")
            val res = ApiClient.instance.UserSavecomicAction(ComicID, UserID )
            val body = res.body()
            if (body != null) {
                Log.d("UserSavecomicAction", "call UserSavecomicAction")
                SaveAction(body.RM, body?.RC)
            } else {
                SaveAction("can't call api", 405)
            }
        }catch (e: Exception){
            Log.e("UserlikecomicAction", "Lỗi trong UserlikecomicAction", e)
            SaveAction("server error", 500)
        }
    }

    suspend fun Userreplycomment(
        UserID: Int,
        ComicID: Int,
        ParentID: Int,
        Content: String
    ): ComentPostRS {
        return try {
            val reply = ComentPostRQ(
                UserID = UserID,
                ComicID = ComicID,
                ParentID = ParentID,
                content = Content,
            )
            val res = ApiClient.instance.Userreplycomment(reply)
            val body = res.body()
            if (body != null) {
                Log.d("Userreplycomment", "call Userreplycomment")
                ComentPostRS(body.RM, body.RC, body.RD)
            } else {
                ComentPostRS("can't call api", 405, null)
            }

        } catch (e: Exception) {
            Log.e("Userreplycomment", "Lỗi khi gửi phản hồi", e)
            ComentPostRS("server error", 500, null)
        }
    }

    suspend fun Userdeletecomment(
        UserID: Int,
        CommentId: Int,
        ComicID: Int
    ): deleteCommentres {
        return try {
            val res = ApiClient.instance.Userdeletecomment(UserID, CommentId, ComicID)
            val body = res.body()
            if (body != null) {
                Log.d("Userdeletecomment", "call Userdeletecomment")
                deleteCommentres(body.RM, body.RC, body.RD)
            } else {
                deleteCommentres("can't call api", 405, null)
            }

        }catch (e: Exception){
            Log.e("Userdeletecomment", "Lỗi khi gửi phản hồi", e)
            deleteCommentres("server error", 500, null)
        }
    }


    suspend fun UserdeleteChaptercomment(
        UserID: Int,
        CommentId: Int,
        ComicID: Int,
        ChapterID: Int
    ): deleteCommentres {
        return try {
            val res = ApiClient.instance.deleteChapterComment(UserID, ComicID, ChapterID, CommentId)
            Log.d(
                "Userdeletecomment",
                "Input -> UserID=$UserID, CommentId=$CommentId, ComicID=$ComicID, ChapterID=$ChapterID"
            )
            val body = res.body()
            if (body != null) {
                Log.d("Userdeletecomment", "call Userdeletecomment")
                deleteCommentres(body.RM, body.RC, body.RD)
            } else {
                deleteCommentres("can't call api", 405, null)
            }

        }catch (e: Exception){
            Log.e("Userdeletecomment", "Lỗi khi gửi phản hồi", e)
            deleteCommentres("server error", 500, null)
        }
    }


    suspend fun UserreplyChaptercomment(
        UserID: Int,
        ComicID: Int,
        ParentID: Int,
        ChapterID: Int,
        Content: String
    ): ComentPostRS {
        return try {
            val reply = ComentChapterPostRQ(
                UserID = UserID,
                ComicID = ComicID,
                ParentID = ParentID,
                ChapterID = ChapterID,
                content = Content,
            )
            val res = ApiClient.instance.UserreplyChaptercomment(reply)
            val body = res.body()
            if (body != null) {
                Log.d("Userreplycomment", "call Userreplycomment")
                ComentPostRS(body.RM, body.RC, body.RD)
            } else {
                ComentPostRS("can't call api", 405, null)
            }

        } catch (e: Exception) {
            Log.e("Userreplycomment", "Lỗi khi gửi phản hồi", e)
            ComentPostRS("server error", 500, null)
        }
    }

    suspend fun FectAllFrame(): FramelistRS{
        return try {
            var res = ApiClient.instance.FectAllFrame()
            var body = res.body()
            if (body != null) {
                Log.d("FectAllFrame", "call FectAllFrame")
                FramelistRS(body.RM, body.RC, body.RD)
            } else {
                FramelistRS("can't call api", 405, null)
            }

        }catch (e :Exception){
            Log.e("FectAllFrame", "Lỗi khi gửi phản hồi", e)
            FramelistRS("server error", 500, null)
        }
    }

    suspend fun buyFrame( FrameID: Int, UserID: Int): byFrameRS {
        return try{
            var res = ApiClient.instance.BuyFrame(buyFrameBody(
                    UserID = UserID,
                    FrameID = FrameID
                )
            )
            var body = res.body()
            if(body != null){
                Log.d("buyFrame", "call buyFrame")
                byFrameRS(body.RM, body.RC, body.RD)
            }else{
                byFrameRS("can't call api", 405, null)
            }
        }catch(e :Exception){
            Log.e("DEBUG_COMIC", "Lỗi trong buyFrame", e)
            byFrameRS("server error", 500, null)
        }
    }

    suspend fun setDefaultFrame(UserID: Int, FrameID: Int): basicRs{
        return try{
            var res = ApiClient.instance.setDefaultFrame(SetDefaultFrameRequest(
                UserID = UserID,
                FrameID = FrameID
            ))
            var body = res.body()
            if(body != null){
                Log.d("setDefaultFrame", "call setDefaultFrame")
                basicRs(body.RM, body.RC)
            }else{
                basicRs("can't call api", 405)
            }
        }catch (e :Exception){
            Log.e("DEBUG_COMIC", "Lỗi trong setDefaultFrame", e)
            basicRs("server error", 500)
        }
    }

    suspend fun ActiveCoupon(UserID: Int, CouponCode: String): ActiveCouponRS {
        return try{
            var res = ApiClient.instance.ActiveCoupon(
                activeCouponRequest(
                    userId = UserID,
                    code = CouponCode
                )
            )
            var body = res.body()
            Log.d("ActiveCoupon", body.toString())
            if(body != null){
                Log.d("ActiveCoupon", "call ActiveCoupon")
                ActiveCouponRS(body.RM, body.RC, body.RD)
            }else{
                val errorJson = res.errorBody()?.string()
                val ER = Gson().fromJson(errorJson, ActiveCouponRS::class.java)
                ActiveCouponRS(ER.RM, 405, null)
            }
        }catch (e: Exception){
            Log.e("DEBUG_COMIC", "Lỗi trong ActiveCoupon", e)
            ActiveCouponRS("server error", 500, null)
        }
    }

    suspend fun UserEditComment(UserID: Int, CommentID: Int, Content: String): basicRs {
        return try{
            var res = ApiClient.instance.UserEditComment(
                UserID = UserID,
                CommentID = CommentID,
                EditCommentRequest(
                    content = Content
                )
            )
            var body = res.body()
            if(body != null){
                Log.d("UserEditComment", "call UserEditComment")
                basicRs(body.RM, body.RC)
            }else{
                basicRs("can't call api", 405)
            }

        }catch (e: Exception){
            Log.e("DEBUG_COMIC", "Lỗi trong UserEditComment", e)
            basicRs("server error", 500)
        }
    }

    suspend fun UserEditChapterComment(UserID: Int, CommentID: Int, Content: String): basicRs {
        return try{
            var res = ApiClient.instance.UserEditChapterComment(
                UserID = UserID,
                CommentID = CommentID,
                EditCommentRequest(
                    content = Content
                )
            )
            var body = res.body()
            if(body != null){
                Log.d("UserEditComment", "call UserEditComment")
                basicRs(body.RM, body.RC)
            }else{
                basicRs("can't call api", 405)
            }

        }catch (e: Exception){
            Log.e("DEBUG_COMIC", "Lỗi trong UserEditComment", e)
            basicRs("server error", 500)
        }
    }


}
