// api/ApiService.kt
import com.example.myfirstappkotlin.data.models.ActiveCouponRS
import com.example.myfirstappkotlin.data.models.AllComicByCate
import com.example.myfirstappkotlin.data.models.ComentChapterPostRQ
import com.example.myfirstappkotlin.data.models.ComentPostRQ
import com.example.myfirstappkotlin.data.models.ComentPostRS
import com.example.myfirstappkotlin.data.models.ComicResopone
import com.example.myfirstappkotlin.data.models.Comic_mark_sessionRs
import com.example.myfirstappkotlin.data.models.EditCommentRequest
import com.example.myfirstappkotlin.data.models.FetchCoinRS
import com.example.myfirstappkotlin.data.models.FramelistRS
import com.example.myfirstappkotlin.data.models.LikeAction
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
import com.example.myfirstappkotlin.data.models.LoginRequest
import com.example.myfirstappkotlin.data.models.RegisterRequest
import com.example.myfirstappkotlin.data.models.LoginResponse
import com.example.myfirstappkotlin.data.models.ReplyContent
import com.example.myfirstappkotlin.data.models.SaveAction
import com.example.myfirstappkotlin.data.models.SetDefaultFrameRequest
import com.example.myfirstappkotlin.data.models.TransactionData
import com.example.myfirstappkotlin.data.models.activeCouponRequest
import com.example.myfirstappkotlin.data.models.basicRs
import com.example.myfirstappkotlin.data.models.buyFrameBody
import com.example.myfirstappkotlin.data.models.byFrameRS
import com.example.myfirstappkotlin.data.models.chapterRseponse
import com.example.myfirstappkotlin.data.models.codeValidateRQ
import com.example.myfirstappkotlin.data.models.deleteCommentres
import com.example.myfirstappkotlin.data.models.fectComic
import com.example.myfirstappkotlin.data.models.fectComicResponse
import com.example.myfirstappkotlin.data.models.oldPassValidateRQ
import com.example.myfirstappkotlin.data.models.userReadingHis
import com.example.myfirstappkotlin.ui.model.AuthenController
import okhttp3.MultipartBody
import okhttp3.MultipartBody.*
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @GET("api/Comic/TopComicbyviews")
    suspend fun getTopComics() : Response<ComicResopone>

    @GET("api/Comic/GetComicby/{otp}")
    suspend fun getComicby(
        @Path("otp") otp: String
    ): Response<ComicResopone>

    @GET("api/Comic/{comicID}/{UserID}")
    suspend fun getComicByID(
        @Path("comicID") comicID: String,
        @Path("UserID") UserID: String
    ): Response<fectComicResponse>

    @GET("api/Comic/chapter/{UserID}/{comicID}/{chapterNumber}")
    suspend fun fectChapterByID(
        @Path("UserID") UserID: Int,
        @Path("comicID") comicID: String,
        @Path("chapterNumber") chapterNumber: Int
    ): Response<chapterRseponse>

    @POST("api/User/newReadingHistory")
    suspend fun newReading(
        @Body request: userReadingHis
    ): Response<basicRs>

    @GET("api/Category/getAllComicByCategory")
    suspend fun getAllComicByCate() : Response<AllComicByCate>

    @POST("api/User/likeComic/{UserID}/{ComicID}")
    suspend fun UserlikecomicAction(
        @Path("ComicID") ComicID: String,
        @Path("UserID") UserID: Int
    ) : Response<LikeAction>

    @POST("api/User/savecomic/{UserID}/{ComicID}")
    suspend fun UserSavecomicAction(
        @Path("ComicID") ComicID: String,
        @Path("UserID") UserID: Int
    ) : Response<SaveAction>

    @GET("api/User/Allsavecomic/{UserID}")
    suspend fun getComicMarkSession(
        @Path("UserID") UserID: Int
    ) : Response<Comic_mark_sessionRs>

    @GET("api/User/Alllikedcomic/{UserID}")
    suspend fun getComicMarkLikedSession(
        @Path("UserID") UserID: Int
    ) : Response<Comic_mark_sessionRs>

    @Multipart
    @POST("api/User/UploadAvatar")
    suspend fun uploadAvatar(
        @Part("UserID") userId: Int,
        @Part ("oldImg") oldImg: String,
        @Part avatar: MultipartBody.Part
    ): Response<AuthenController.Rs>

    @Multipart
    @POST("api/User/UploadBackground")
    suspend fun UploadBackground(
        @Part("UserID") userId: Int,
        @Part ("oldImg") oldImg: String,
        @Part newBackground: MultipartBody.Part
    ): Response<AuthenController.Rs>

    @GET("api/User/me/{UserID}")
    suspend fun fecthMe(
        @Path("UserID") UserID: Int
    ) : Response<LoginResponse>

    @POST("api/User/replycomment")
    suspend fun Userreplycomment(
        @Body request: ComentPostRQ
    ): Response<ComentPostRS>

    @DELETE("api/User/deletecomment/{UserID}/{CommentId}/{ComicID}")
    suspend fun Userdeletecomment(
        @Path("UserID") UserID: Int,
        @Path("CommentId") CommentId: Int,
        @Path("ComicID") ComicID: Int
    ): Response<deleteCommentres>

    @GET("api/Avatar/getframe")
    suspend fun FectAllFrame() : Response<FramelistRS>

    @POST("api/Frame/buyframe")
    suspend fun BuyFrame(
        @Body request: buyFrameBody
    ): Response<byFrameRS>

    @POST("api/Frame/setDefaultFrame")
    suspend fun setDefaultFrame(
        @Body request: SetDefaultFrameRequest
    ): Response<basicRs>

    @POST("api/Coupon/ActiveCoupon")
    suspend fun ActiveCoupon(
        @Body request: activeCouponRequest
    ) : Response<ActiveCouponRS>


    @POST("api/Payment/generateCodepayment")
    suspend fun generateCodepayment(
        @Body request: TransactionData
    ) : Response<basicRs>


    @DELETE("api/Comment/deleteChapterComment/{UserID}/{ComicID}/{ChapterID}/{CommentID}")
    suspend fun deleteChapterComment(
        @Path("UserID") UserID: Int,
        @Path("ComicID") ComicID: Int,
        @Path("ChapterID") ChapterID: Int,
        @Path("CommentID") CommentID: Int
        ): Response<deleteCommentres>

    @POST("api/Comment/replycomment")
    suspend fun UserreplyChaptercomment(
        @Body request: ComentChapterPostRQ
    ): Response<ComentPostRS>

    @PUT("api/Comment/editcomment/{UserID}/{CommentID}")
    suspend fun UserEditComment(
        @Path("UserID") UserID: Int,
        @Path("CommentID") CommentID: Int,
        @Body request: EditCommentRequest
    ): Response<basicRs>

    @PUT("api/Comment/editchaptercomment/{UserID}/{CommentID}")
    suspend fun UserEditChapterComment(
        @Path("UserID") UserID: Int,
        @Path("CommentID") CommentID: Int,
        @Body request: EditCommentRequest
    ): Response<basicRs>

    @POST("api/User/ValidateOldpass")
    suspend fun ValidateOldpass(
       @Body request: oldPassValidateRQ
    ): Response<basicRs>

    @POST("api/User/Vetificode")
    suspend fun Vetificode(
        @Body request: codeValidateRQ
    ): Response<basicRs>

    @GET("api/User/fetchCointransaction/{UserID}")
    suspend fun fetchCointransaction(
        @Path("UserID") UserID: Int
    ): Response<FetchCoinRS>

}
