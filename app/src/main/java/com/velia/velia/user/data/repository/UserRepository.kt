package com.velia.velia.user.data.repository

import com.velia.velia.user.domain.model.CreationUser
import com.velia.velia.user.domain.model.User
import com.velia.velia.user.ui.LoginUser
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    val user: StateFlow<User>

    suspend fun refresh()

    fun addUser(creationUser: CreationUser)


    fun loginUser(loginUser: LoginUser)

}