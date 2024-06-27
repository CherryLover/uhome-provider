package com.utec.utec.pro.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utec.utec.pro.arch.UiState
import com.utec.utec.pro.db.DatabaseManager
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.db.bean.UserDo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * @description
 * @author: Created jiangjiwei in 2024/6/24 09:50
 */
class MainViewModel(private val app: Application) : AndroidViewModel(app) {

  companion object {
    private const val TAG = "MainViewModel"
  }

  private val db by lazy { DatabaseManager(app.applicationContext) }

//  val userState: StateFlow<UiState<List<UserDo>>> = flow {
//    emit(UiState(isLoading = true, emptyList<UserDo>()))
//    val allUser = db.getAllUser()
//    emit(UiState(isLoading = false, allUser))
//  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState(false, emptyList()))

  private val _apState = MutableStateFlow(UiState(isLoading = true, emptyList<ApDo>()))
  val apState: StateFlow<UiState<List<ApDo>>> = _apState.asStateFlow()

  private val _userState = MutableStateFlow(UiState(isLoading = true, emptyList<UserDo>()))
  val userState: StateFlow<UiState<List<UserDo>>> = _userState.asStateFlow()

  fun fetchData() {
    fetchAllUser()
    fetchAllAp()
  }

  private fun fetchAllUser() {
    viewModelScope.launch {
      try {
        val allUser = db.getAllUser()
        _userState.value = UiState(isLoading = false, data = allUser)
      } catch (e: Exception) {
        _userState.value = UiState(isLoading = false, data = emptyList())
      }
    }
  }

  private fun fetchAllAp() {
    viewModelScope.launch {
      try {
        val allAp = db.getAllAp()
        _apState.value = UiState(isLoading = false, data = allAp)
      } catch (e: Exception) {
        _apState.value = UiState(isLoading = false, data = emptyList())
      }
    }
  }

  fun addAp(ssid: String, pwd: String, used: Boolean) {
    viewModelScope.launch {
      try {
        if (used) {
          _apState.value.data.filter { it.current == 1 }
            .forEach {
              db.updateAp(it.copy(current = 0))
            }
        }
        db.addAp(ApDo(ssid = ssid, pwd = pwd, current = if (used) 1 else 0))
        fetchAllAp() // 重新获取所有AP并更新UI状态
      } catch (e: Exception) {
        _apState.value = UiState(isLoading = false, data = _apState.value.data)
      }
    }
  }

  fun changeApUsed(it: Long) {
    Log.d(TAG, "update AP used state, id is $it");
    viewModelScope.launch {
      try {
        _apState.value.data.filter { it.current == 1 }
          .forEach {
            db.updateAp(it.copy(current = 0))
          }
        db.updateAp(_apState.value.data.first { ap-> ap.id == it }.copy(current = 1))
        fetchAllAp() // 重新获取所有AP并更新UI状态
      } catch (e: Exception) {
        _apState.value = UiState(isLoading = false, data = _apState.value.data)
      }
    }
  }

  fun deleteAp(it: Long) {
    Log.d(TAG, "delete AP, id is $it");
    viewModelScope.launch {
      try {
        db.deleteAp(it)
        fetchAllAp() // 重新获取所有AP并更新UI状态
      } catch (e: Exception) {
        _apState.value = UiState(isLoading = false, data = _apState.value.data)
      }
    }
  }

  fun addUser(name: String, pwd: String, used: Boolean) {
    viewModelScope.launch {
      try {
        if (used) {
          _userState.value.data.filter { it.current == 1 }
            .forEach {
              db.updateUser(it.copy(current = 0))
            }
        }
        db.addUser(UserDo(name = name, pwd = pwd, current = if (used) 1 else 0))
        fetchAllUser() // 重新获取所有User并更新UI状态
      } catch (e: Exception) {
        _userState.value = UiState(isLoading = false, data = _userState.value.data)
      }
    }
  }

  fun changeUserUsed(it: Long) {
    Log.d(TAG, "update User used state, id is $it");
    viewModelScope.launch {
      try {
        _userState.value.data.filter { it.current == 1 }
          .forEach {
            db.updateUser(it.copy(current = 0))
          }
        db.updateUser(_userState.value.data.first { user-> user.id == it }.copy(current = 1))
        fetchAllUser() // 重新获取所有User并更新UI状态
      } catch (e: Exception) {
        _userState.value = UiState(isLoading = false, data = _userState.value.data)
      }
    }
  }

  fun deleteUser(it: Long) {
    Log.d(TAG, "delete User, id is $it");
    viewModelScope.launch {
      try {
        db.deleteUser(it)
        fetchAllUser() // 重新获取所有User并更新UI状态
      } catch (e: Exception) {
        _userState.value = UiState(isLoading = false, data = _userState.value.data)
      }
    }
  }
}