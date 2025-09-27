package com.example.myfirstappkotlin.ui.model

import ApiClient
import android.content.ContentValues
import android.content.Context
import androidx.lifecycle.ViewModel
import android.util.Log
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import android.util.Base64
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import androidx.lifecycle.viewModelScope
import com.example.myfirstappkotlin.data.models.FetchCoinRS
import com.example.myfirstappkotlin.data.models.LoginRequest
import com.example.myfirstappkotlin.data.models.RegisterRequest
import com.example.myfirstappkotlin.data.models.TransactionData
import com.example.myfirstappkotlin.data.models.basicRs
import com.example.myfirstappkotlin.data.models.codeValidateRQ
import com.example.myfirstappkotlin.data.models.oldPassValidateRQ
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.OutputStream
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec


class AuthenController : ViewModel() {
    var user = SessionManager.currentUser
    data class Rs(
        val RM: String,
        val RC: Int
    )

    fun createAvatarPart(byteArray: ByteArray): MultipartBody.Part {
        val requestBody = byteArray.toRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("NewAvatarImg", "avatar.jpg", requestBody)
    }

    fun createAbackgroundpart(byteArray: ByteArray): MultipartBody.Part {
        val requestBody = byteArray.toRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("newBackground", "background.jpg", requestBody)
    }

    fun authenticate(email: String, password: String, onResult: (Rs) -> Unit) {
        viewModelScope.launch {
            try {
                val res = ApiClient.instance.login(
                    LoginRequest(email.trim(), password.trim())
                )
                val body = res.body()
                if (body != null) {
                    if(body.RC == 200){
                        WSManager.client.connect(body.RD.User.id)
                    }
                    SessionManager.token = body.RD?.Token ?: ""
                    SessionManager.currentUser = body.RD?.User
                    SessionManager.isAuthen = true
                    onResult(Rs(body.RM, body.RC))
                } else {
                    onResult(Rs("can't call api", 405))
                }
            } catch (e: Exception) {
                Log.e("DEBUG_LOGIN", "Lỗi trong authenticate", e)
                onResult(Rs("server error", 500))
            }
        }
    }


    fun Register(email: String, password: String, username: String, onResult: (Rs) -> Unit){
        viewModelScope.launch {
            try {
                val res = ApiClient.instance.register(RegisterRequest(email.trim(), username.trim(), password.trim()))
                val body = res.body()
                if(body != null){
                    onResult(Rs(body.RM, body.RC))
                }
            }catch (e: Exception){
                Log.e("DEBUG_LOGIN", "Lỗi trong authenticate", e)
                onResult(Rs("server error", 500))
            }
        }

    }

    suspend fun UploadAvatar(context: Context, avatar: ByteArray): Rs {
        return try {
            val userId = user?.id ?: return Rs("Missing user", 405)
            val avatarPart = createAvatarPart(avatar)
            val oldImg = user?.avatar ?: ""
            val res = ApiClient.instance.uploadAvatar(userId, oldImg, avatarPart)
            val body = res.body()

            body?.let { Rs(it.RM, it.RC) } ?: Rs("can't call api", 405)
        } catch (e: Exception) {
            Log.e("DEBUG_AVATAR", "Lỗi khi upload avatar", e)
            Toast.makeText(context, "server error", Toast.LENGTH_SHORT).show()
            Rs("server error", 500)
        }
    }

    suspend fun UploadBackground(context: Context, background: ByteArray): Rs {
        return try {
            val userId = user?.id ?: return Rs("Missing user", 405)
            val backgroundpart = createAbackgroundpart(background)
            val oldImg = user?.background ?: ""
            val res = ApiClient.instance.UploadBackground(userId, oldImg, backgroundpart)
            val body = res.body()

            body?.let { Rs(it.RM, it.RC) } ?: Rs("can't call api", 405)
        } catch (e: Exception) {
            Log.e("DEBUG_AVATAR", "Lỗi khi upload avatar", e)
            Toast.makeText(context, "server error", Toast.LENGTH_SHORT).show()
            Rs("server error", 500)
        }
    }

    suspend fun fecthMe(): Rs {
        return try {
            val res = ApiClient.instance.fecthMe(user?.id ?: 0)
            val body = res.body()

            if (body != null) {
                if (body.RC == 200) {
                    SessionManager.currentUser = body.RD?.User
                } else {
                    SessionManager.token = ""
                    SessionManager.currentUser = null
                    SessionManager.isAuthen = false
                }
                Rs(body.RM, body.RC)
            } else {
                Rs("can't call api", 405)
            }
        } catch (e: Exception) {
            Log.e("DEBUG_LOGIN", "Lỗi trong authenticate", e)
            Rs("server error", 500)
        }
    }

    fun logout(context: Context) {
        user = null
        SessionManager.currentUser = null
        SessionManager.token = ""
        SessionManager.isAuthen = false
        val sharedPref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            clear()
            apply()
        }
    }

    suspend fun generateCodepayment(transaction: TransactionData): basicRs {
        return try{
            val res = ApiClient.instance.generateCodepayment(transaction)
            val body = res.body()
            if(body != null){
                basicRs(body.RM, body.RC)
            }else{
                basicRs("can't call api", 405)
            }

        }catch(e :Exception){
            Log.d("DEBUG_LOGIN", "Lỗi trong authenticate", e)
            basicRs("server error", 500)
        }

    }

    fun encryptAESShort(data: String, secretKey: String): String {
        val keySpec = SecretKeySpec(secretKey.toByteArray(), "AES")
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        val encrypted = cipher.doFinal(data.toByteArray())
        val base64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        return base64.take(10).uppercase() // lấy 10 ký tự đầu, chuyển sang chữ hoa
    }


    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String = "qr_code.png"): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/QR Codes")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val contentResolver = context.contentResolver
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return null

        try {
            contentResolver.openOutputStream(uri)?.use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            } ?: run {
                Toast.makeText(context, "Không thể mở file để lưu", Toast.LENGTH_SHORT).show()
                return null
            }

            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            contentResolver.update(uri, contentValues, null, null)

            return uri
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    suspend fun OldpassValid(UserID: Int, OldPass: String): basicRs {
        return try {
            var res = ApiClient.instance.ValidateOldpass(
                oldPassValidateRQ(
                    UserID = UserID,
                    oldPass = OldPass
                )
            )
            var body = res.body()
            if(body != null){
                Log.d("OldpassValid", "call OldpassValid")
                basicRs(body.RM, body.RC)
            }else {
                basicRs("can't call api", 405)
            }
        }catch (
            e: Exception) {
            Log.e("DEBUG_COMIC", "Lỗi trong OldpassValid", e)
            basicRs("server error", 500)
        }
    }

    suspend fun Vetificode(UserID: Int, Code: String, newPass: String): basicRs {
        return try {
            var res = ApiClient.instance.Vetificode(
                codeValidateRQ(
                    UserID = UserID,
                    resetCode = Code,
                    newPass = newPass
                )
            )
            var body = res.body()
            if(body != null){
                Log.d("Vetificode", "call Vetificode")
                basicRs(body.RM, body.RC)
            }else {
                basicRs("can't call api", 405)
                }
        }catch (
            e: Exception) {
            Log.e("DEBUG_COMIC", "Lỗi trong Vetificode", e)
            basicRs("server error", 500)
        }
    }


    suspend fun fetchCointransaction(UserID: Int): FetchCoinRS {
        return try {
            val res = ApiClient.instance.fetchCointransaction(UserID)
            val body = res.body()
            if (body != null) {
                FetchCoinRS(body.RM, body.RC, body.RD)
            } else {
                FetchCoinRS("can't call api", 405, null)
            }
        } catch (e: Exception) {
            Log.e("DEBUG_COMIC", "Lỗi trong fetchCointransaction", e)
            FetchCoinRS("server error", 500, null)
        }
    }
}


