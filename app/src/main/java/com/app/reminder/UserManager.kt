package com.app.reminder

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.util.Log

data class User(
    val username: String,
    val password: String,
    val programStudi: String = ""
)

class UserManager(
    private val context: Context
) {
    private val sharedPref =
        context.getSharedPreferences(
            "USER_DATA",
            Context.MODE_PRIVATE
        )

    private val gson = Gson()

    private val USER_LIST_KEY = "USER_LIST"
    private val CURRENT_USER_KEY = "CURRENT_USER"

    private fun getUserList(): MutableList<User> {

        val json =
            sharedPref.getString(
                USER_LIST_KEY,
                null
            )

        val type =
            object : TypeToken<MutableList<User>>() {}.type

        return if (json != null)
            gson.fromJson(json, type)
        else
            mutableListOf()

    }

    private fun saveUserList(
        userList: MutableList<User>
    ) {

        val json = gson.toJson(userList)

        sharedPref.edit()
            .putString(USER_LIST_KEY, json)
            .apply()

    }

    fun register(
        username: String,
        password: String
    ): Boolean {

        val userList = getUserList()

        if (userList.any {
                it.username == username
            }) {

            return false

        }

        userList.add(

            User(

                username = username,

                password = password,

                programStudi = ""

            )

        )

        saveUserList(userList)

        return true

    }

    fun login(
        username: String,
        password: String
    ): Boolean {

        val userList = getUserList()

        val user = userList.find {

            it.username == username &&
                    it.password == password

        }

        return if (user != null) {

            sharedPref.edit()

                .putString(
                    CURRENT_USER_KEY,
                    user.username
                )

                .apply()

            true

        } else {

            false

        }

    }

    fun getCurrentUser(): String? {

        return sharedPref.getString(
            CURRENT_USER_KEY,
            null
        )

    }

    fun logout() {

        Log.d("LOGOUT_TEST", "logout() dipanggil")

        sharedPref.edit()
            .remove(CURRENT_USER_KEY)
            .apply()

        val session =
            context.getSharedPreferences(
                "UserSession",
                Context.MODE_PRIVATE
            )

        session.edit()
            .putBoolean(
                "IS_LOGGED_IN",
                false
            )
            .remove("CURRENT_USER")
            .apply()

        val isLoggedIn =
            session.getBoolean(
                "IS_LOGGED_IN",
                true
            )
        Log.d(
            "LOGOUT_TEST",
            "IS_LOGGED_IN = $isLoggedIn"
        )
    }

    // ==========================
    // PROGRAM STUDI
    // ==========================

    fun getProgramStudi(): String {

        val currentUser = getCurrentUser()

        val user = getUserList().find {

            it.username == currentUser

        }

        return user?.programStudi ?: ""

    }

    fun updateProgramStudi(
        programStudi: String
    ) {

        val currentUser = getCurrentUser()

        val userList = getUserList()

        val index = userList.indexOfFirst {

            it.username == currentUser

        }

        if (index != -1) {

            val oldUser = userList[index]

            userList[index] = oldUser.copy(
                programStudi = programStudi
            )

            saveUserList(userList)

        }

    }

    // ==========================
    // PASSWORD
    // ==========================

    fun updatePassword(
        oldPassword: String,
        newPassword: String
    ): Boolean {

        val currentUser = getCurrentUser()

        val userList = getUserList()

        val index = userList.indexOfFirst {

            it.username == currentUser

        }

        if (index == -1)
            return false

        val user = userList[index]

        if (user.password != oldPassword)
            return false

        userList[index] = user.copy(
            password = newPassword
        )

        saveUserList(userList)

        return true

    }

}