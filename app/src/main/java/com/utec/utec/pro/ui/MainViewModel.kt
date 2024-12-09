package com.utec.utec.pro.ui

import android.app.Application
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.utec.utec.pro.arch.UiState
import com.utec.utec.pro.db.DatabaseHelper
import com.utec.utec.pro.db.DatabaseManager
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.db.bean.UserDo
import com.utec.utec.pro.tool.FileUtil
import com.utec.utec.pro.tool.NetRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.TimeZone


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

  private val _exportState = MutableStateFlow(UiState(isLoading = false, 0))
  val exportState: StateFlow<UiState<Int>> = _exportState.asStateFlow()

  private val _kvListState = MutableStateFlow(UiState(isLoading = true, emptyList<KvDo>()))
  val kvListState: StateFlow<UiState<List<KvDo>>> = _kvListState.asStateFlow()

  private val _kvFetchListState = MutableStateFlow(UiState(isLoading = true, emptyList<KvDo>()))
  val kvFetchListState: StateFlow<UiState<List<KvDo>>> = _kvFetchListState.asStateFlow()

  private val remoteKvList = mutableListOf<KvDo>()

  fun fetchData() {
    Log.d(TAG, "timezone ${TimeZone.getDefault().id}")

    fetchAllUser()
    fetchAllAp()
//    fetchAllKv()

    viewModelScope.launch {
      remoteKvList.clear()
      remoteKvList.addAll(NetRepo.fetchRemoteKvList())
    }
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

  fun fetchAllKv() {
    viewModelScope.launch {
      try {
        val allKv = db.listKv()
        _kvListState.value = UiState(isLoading = false, data = allKv)
      } catch (e: Exception) {
        _kvListState.value = UiState(isLoading = false, data = emptyList())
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

  fun exportConfig() {
    viewModelScope.launch {
      val configMap = mutableMapOf<String, Any>()
      configMap.put("user", db.getAllUser())
      configMap.put("ap", db.getAllAp())
      val jsonString = Gson().toJson(configMap)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        FileUtil.writeJsonToDownload(app.applicationContext, "uhome_runtime.json", jsonString)
        _exportState.value = UiState(isLoading = false, 1)
        delay(2000)
        _exportState.value = UiState(isLoading = false, 0)
      }
    }
  }

  fun importConfig(uri: Uri) {
    val jsonString = FileUtil.readTextByUri(app.applicationContext, uri)
    Log.d(TAG, "read json result $jsonString");
    if (jsonString.isEmpty()) {
      return
    }
    val configMap = Gson().fromJson(jsonString, Map::class.java)
    val userListOrigin = configMap["user"] as? List<Map<String, Any>> ?:return
    val apListOrigin = configMap["ap"] as? List<Map<String, Any>> ?:return
    val userList = userListOrigin.map {
      UserDo(
        name = it["name"] as String,
        pwd = it["pwd"] as String,
        current = (it["current"] as Double).toInt()
      )
    }
    val apList = apListOrigin.map {
      ApDo(
        ssid = it["ssid"] as String,
        pwd = it["pwd"] as String,
        current = (it["current"] as Double).toInt()
      )
    }
    viewModelScope.launch {
      try {
        db.deleteAllUser()
        db.deleteAllAp()
        db.addAllUser(userList)
        db.addAllAp(apList)
        fetchAllUser()
        fetchAllAp()
      } catch (e: Exception) {
        e.printStackTrace()
        _userState.value = UiState(isLoading = false, data = _userState.value.data)
        _apState.value = UiState(isLoading = false, data = _apState.value.data)
      }
    }
  }

  fun addKv(it: KvDo) {
    viewModelScope.launch {
      try {
        db.addKv(it)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  fun listKv() {
    viewModelScope.launch {
      try {
        val kvList = db.listKv()
        kvList.forEach {
          Log.d(TAG, "key: ${it.key}, value: ${it.value}, type: ${it.type}")
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  fun deleteKv(key: String) {
    viewModelScope.launch {
      try {
        db.deleteKv(key)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  fun updateKv(kv: KvDo) {
    viewModelScope.launch {
      try {
        db.updateKv(kv)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  private val DELAY_FETCH_LIST by lazy {
    val list = mutableListOf<KvDo>()
    repeat(5) {
      list.add(KvDo("key$it", "value$it", DatabaseHelper.KV_TYPE_STRING, "desc$it", true))
    }
    list
  }

  fun fetchRemoteAllKv() {
    viewModelScope.launch {
      val localKv = db.listKv()
      val diffList = remoteKvList.filter { remote-> localKv.none { local-> local.key == remote.key } }
      _kvFetchListState.value = UiState(isLoading = false, data = diffList)
    }
  }

  fun useRemoteKv(it: KvDo) {
    viewModelScope.launch {
      Log.d(TAG, "use remote kv ${it.key}")
      val idx = remoteKvList.indexOfFirst { remote-> remote.key == it.key }
      if (idx >= 0) {
        remoteKvList.removeAt(idx)
        addKv(it)
      }
      _kvFetchListState.value = UiState(isLoading = false, data = remoteKvList)
    }
  }


}