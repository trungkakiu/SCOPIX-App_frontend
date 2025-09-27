package com.example.myfirstappkotlin.data.repository

import ComicsModel
import androidx.lifecycle.ViewModel
import com.example.myfirstappkotlin.data.models.Comic_mark_sessionRs

class Comic_mark_controller : ViewModel() {


    suspend fun getComicMarkSession(UserID : Int): Comic_mark_sessionRs {
        return try {
            val res = ApiClient.instance.getComicMarkSession(UserID)
            val body = res.body()
            if (body != null) {
                Comic_mark_sessionRs(body.RM, body.RC, body.RD ?: emptyList() )
            } else {
                Comic_mark_sessionRs("can't call api", 405, emptyList())
            }
        }catch (e: Exception){
            Comic_mark_sessionRs("server error", 500, emptyList())
        }
    }

    suspend fun getComicMarkLikedSession(UserID : Int): Comic_mark_sessionRs {
        return try {
            val res = ApiClient.instance.getComicMarkLikedSession(UserID)
            val body = res.body()
            if (body != null) {
                Comic_mark_sessionRs(body.RM, body.RC, body.RD ?: emptyList() )
            } else {
                Comic_mark_sessionRs("can't call api", 405, emptyList())
            }
        }catch (e: Exception){
            Comic_mark_sessionRs("server error", 500, emptyList())
        }
    }
}