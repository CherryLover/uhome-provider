package com.utec.utec.pro.ui

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import com.utec.utec.pro.arch.UiState
import com.utec.utec.pro.db.DatabaseHelper
import com.utec.utec.pro.db.DatabaseManager
import com.utec.utec.pro.db.bean.ApDo
import com.utec.utec.pro.db.bean.BuildDetailDo
import com.utec.utec.pro.db.bean.BuildsData
import com.utec.utec.pro.db.bean.KvDo
import com.utec.utec.pro.db.bean.ProjectDo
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
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.TimeZone

/**
 * 安装选项（密封类）
 */
sealed class InstallOption {
  data class NotInstalled(val newVersion: Long) : InstallOption()
  data class NeedUpgrade(
    val currentVersion: Long,
    val newVersion: Long,
    val uninstallFirst: Boolean = false
  ) : InstallOption()
  data class NeedDowngrade(
    val currentVersion: Long,
    val newVersion: Long
  ) : InstallOption()
  data class SameVersion(val currentVersion: Long) : InstallOption()
}

/**
 * @description
 * @author: Created jiangjiwei in 2024/6/24 09:50
 */
class MainViewModel(private val app: Application) : AndroidViewModel(app) {

  companion object {
    private const val TAG = "MainViewModel"
  }

  @Serializable
  private data class Config(
    val user: List<UserDo>,
    val ap: List<ApDo>
  )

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
      val config = Config(
        user = db.getAllUser(),
        ap = db.getAllAp()
      )
      val jsonString = Json.encodeToString(config)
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
    Log.d(TAG, "read json result $jsonString")
    if (jsonString.isEmpty()) {
      return
    }

    try {
      val config = Json.decodeFromString<Config>(jsonString)
      viewModelScope.launch {
        try {
          db.deleteAllUser()
          db.deleteAllAp()
          db.addAllUser(config.user)
          db.addAllAp(config.ap)
          fetchAllUser()
          fetchAllAp()
        } catch (e: Exception) {
          e.printStackTrace()
          _userState.value = UiState(isLoading = false, data = _userState.value.data)
          _apState.value = UiState(isLoading = false, data = _apState.value.data)
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
      Log.e(TAG, "Failed to parse config JSON", e)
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

  // ===== 构建监控相关 =====

  // 项目列表状态
  private val _projectsState = MutableStateFlow(UiState(isLoading = true, emptyList<ProjectDo>()))
  val projectsState: StateFlow<UiState<List<ProjectDo>>> = _projectsState.asStateFlow()

  // 构建列表状态
  private val _buildsState = MutableStateFlow(
    UiState(isLoading = true, BuildsData(builds = emptyList(), total = 0, offset = 0))
  )
  val buildsState: StateFlow<UiState<BuildsData>> = _buildsState.asStateFlow()

  // 构建详情状态
  private val _buildDetailState = MutableStateFlow<UiState<BuildDetailDo?>>(UiState(isLoading = true, null))
  val buildDetailState: StateFlow<UiState<BuildDetailDo?>> = _buildDetailState.asStateFlow()

  // 安装检查状态
  private val _installCheckState = MutableStateFlow<UiState<InstallOption?>>(UiState(isLoading = false, null))
  val installCheckState: StateFlow<UiState<InstallOption?>> = _installCheckState.asStateFlow()

  // 下载进度状态 (0-100, -1 表示未开始)
  private val _downloadProgress = MutableStateFlow(-1)
  val downloadProgress: StateFlow<Int> = _downloadProgress.asStateFlow()

  /**
   * 获取项目列表
   */
  fun fetchProjects() {
    viewModelScope.launch {
      _projectsState.value = UiState(isLoading = true, _projectsState.value.data)
      try {
        val response = NetRepo.fetchProjects()
        if (response.success) {
          _projectsState.value = UiState(isLoading = false, response.data)
        } else {
          _projectsState.value = UiState(isLoading = false, emptyList())
        }
      } catch (e: Exception) {
        e.printStackTrace()
        _projectsState.value = UiState(isLoading = false, emptyList())
      }
    }
  }

  /**
   * 获取构建列表（支持分页和筛选）
   * @param jobName 项目名称（可选）
   * @param limit 每页条数
   * @param offset 偏移量
   */
  fun fetchBuilds(jobName: String? = null, limit: Int = 20, offset: Int = 0) {
    viewModelScope.launch {
      _buildsState.value = UiState(isLoading = true, _buildsState.value.data)
      try {
        val response = NetRepo.fetchBuilds(jobName, limit, offset)
        if (response.success) {
          _buildsState.value = UiState(isLoading = false, response.data)
        } else {
          _buildsState.value = UiState(isLoading = false, BuildsData(emptyList(), 0, limit, offset))
        }
      } catch (e: Exception) {
        e.printStackTrace()
        _buildsState.value = UiState(isLoading = false, BuildsData(emptyList(), 0, limit, offset))
      }
    }
  }

  /**
   * 加载更多构建（分页）
   * @param jobName 项目名称（可选）
   * @param limit 每页条数
   */
  fun loadMoreBuilds(jobName: String? = null, limit: Int = 20) {
    viewModelScope.launch {
      val currentData = _buildsState.value.data
      val newOffset = currentData.offset + currentData.builds.size

      // 检查是否还有更多数据
      if (newOffset >= currentData.total) return@launch

      try {
        val response = NetRepo.fetchBuilds(jobName, limit, newOffset)
        if (response.success) {
          // 合并新旧数据
          val mergedBuilds = currentData.builds + response.data.builds
          _buildsState.value = UiState(
            isLoading = false,
            BuildsData(mergedBuilds, response.data.total, limit, newOffset)
          )
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  /**
   * 获取构建详情
   * @param recordId 构建记录 ID
   */
  fun fetchBuildDetail(recordId: String) {
    viewModelScope.launch {
      _buildDetailState.value = UiState(isLoading = true, null)
      try {
        val response = NetRepo.fetchBuildDetail(recordId)
        if (response.success && response.data != null) {
          _buildDetailState.value = UiState(isLoading = false, response.data)
        } else {
          _buildDetailState.value = UiState(isLoading = false, null)
        }
      } catch (e: Exception) {
        e.printStackTrace()
        _buildDetailState.value = UiState(isLoading = false, null)
      }
    }
  }

  /**
   * 下载 APK（使用 Android DownloadManager）
   * @param downloadUrl 下载地址
   * @param versionName 版本名称
   * @param jobName 项目名称
   */
  fun downloadApk(downloadUrl: String, versionName: String, jobName: String) {
    viewModelScope.launch {
      try {
        val request = DownloadManager.Request(Uri.parse(downloadUrl))
          .setTitle("正在下载 APK")
          .setDescription("$jobName v$versionName")
          .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
          .setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            "$jobName-$versionName.apk"
          )

        val downloadManager = app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)
        Log.d(TAG, "APK download started: $jobName-$versionName.apk")
      } catch (e: Exception) {
        e.printStackTrace()
        Log.e(TAG, "Failed to start APK download", e)
      }
    }
  }

  /**
   * 检查应用安装状态
   * @param packageName 包名
   * @param newVersionCode 新版本号
   * @param onResult 检查完成回调
   */
  fun checkAppInstallStatus(
    packageName: String,
    newVersionCode: Long,
    onResult: () -> Unit
  ) {
    viewModelScope.launch {
      try {
        val packageManager = app.packageManager
        val packageInfo = try {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
          } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
          }
        } catch (e: PackageManager.NameNotFoundException) {
          null
        }

        val installOption = if (packageInfo == null) {
          // 未安装
          Log.d(TAG, "📱 应用未安装: $packageName")
          InstallOption.NotInstalled(newVersionCode)
        } else {
          val currentVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
          } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
          }

          Log.d(TAG, "📱 应用已安装: $packageName, 当前版本: $currentVersionCode, 新版本: $newVersionCode")

          when {
            newVersionCode > currentVersionCode -> {
              // 需要升级
              InstallOption.NeedUpgrade(currentVersionCode, newVersionCode)
            }
            newVersionCode < currentVersionCode -> {
              // 需要降级
              InstallOption.NeedDowngrade(currentVersionCode, newVersionCode)
            }
            else -> {
              // 版本相同
              InstallOption.SameVersion(currentVersionCode)
            }
          }
        }

        _installCheckState.value = UiState(isLoading = false, installOption)
        onResult()
      } catch (e: Exception) {
        Log.e(TAG, "检查安装状态失败", e)
        _installCheckState.value = UiState(isLoading = false, null)
      }
    }
  }

  /**
   * 下载并安装 APK
   * @param downloadUrl 下载链接
   * @param versionName 版本名称
   * @param jobName 项目名称
   * @param packageName 包名
   * @param installOption 安装选项
   */
  fun downloadAndInstallApk(
    downloadUrl: String,
    versionName: String,
    jobName: String,
    packageName: String,
    installOption: InstallOption
  ) {
    viewModelScope.launch {
      try {
        // 判断是否需要先卸载
        val needUninstall = when (installOption) {
          is InstallOption.NeedUpgrade -> installOption.uninstallFirst
          is InstallOption.NeedDowngrade -> true
          is InstallOption.SameVersion -> true
          else -> false
        }

        if (needUninstall) {
          Log.d(TAG, "📱 开始卸载应用: $packageName")
          uninstallApp(packageName)
          // 等待卸载操作完成（用户操作）
          delay(1000)
        }

        // 重置下载进度
        _downloadProgress.value = 0

        // 开始下载
        Log.d(TAG, "📥 开始下载 APK: $jobName-$versionName.apk")
        val fileName = "$jobName-$versionName.apk"
        val request = DownloadManager.Request(Uri.parse(downloadUrl))
          .setTitle("正在下载 APK")
          .setDescription("$jobName v$versionName")
          .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
          .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)

        val downloadManager = app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = downloadManager.enqueue(request)

        // 监听下载完成
        monitorDownload(downloadId, fileName)
      } catch (e: Exception) {
        Log.e(TAG, "下载安装失败", e)
        _downloadProgress.value = -1 // 重置进度
      }
    }
  }

  /**
   * 卸载应用
   */
  private fun uninstallApp(packageName: String) {
    try {
      val intent = Intent(Intent.ACTION_DELETE).apply {
        data = Uri.parse("package:$packageName")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      app.startActivity(intent)
    } catch (e: Exception) {
      Log.e(TAG, "卸载应用失败", e)
    }
  }

  /**
   * 监听下载完成并安装
   */
  private fun monitorDownload(downloadId: Long, fileName: String) {
    viewModelScope.launch {
      try {
        val downloadManager = app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        var downloading = true

        while (downloading) {
          val cursor = downloadManager.query(DownloadManager.Query().setFilterById(downloadId))
          if (cursor.moveToFirst()) {
            val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val status = cursor.getInt(statusIndex)

            // 计算下载进度
            val bytesDownloadedIndex = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val bytesTotalIndex = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val bytesDownloaded = cursor.getLong(bytesDownloadedIndex)
            val bytesTotal = cursor.getLong(bytesTotalIndex)

            if (bytesTotal > 0) {
              val progress = ((bytesDownloaded * 100) / bytesTotal).toInt()
              _downloadProgress.value = progress
            }

            when (status) {
              DownloadManager.STATUS_SUCCESSFUL -> {
                Log.d(TAG, "✅ 下载完成，准备安装")
                _downloadProgress.value = 100
                downloading = false
                delay(500) // 让用户看到 100% 进度
                installApk(fileName)
                _downloadProgress.value = -1 // 重置进度
              }
              DownloadManager.STATUS_FAILED -> {
                Log.e(TAG, "❌ 下载失败")
                downloading = false
                _downloadProgress.value = -1 // 重置进度
              }
            }
          }
          cursor.close()
          delay(100) // 优化：从 500ms 改为 100ms，进度更新更流畅
        }
      } catch (e: Exception) {
        Log.e(TAG, "监听下载失败", e)
        _downloadProgress.value = -1 // 重置进度
      }
    }
  }

  /**
   * 安装 APK
   */
  private fun installApk(fileName: String) {
    try {
      val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)

      if (!file.exists()) {
        Log.e(TAG, "❌ APK 文件不存在: ${file.absolutePath}")
        return
      }

      Log.d(TAG, "📦 安装 APK: ${file.absolutePath}")

      val intent = Intent(Intent.ACTION_VIEW).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          val apkUri = FileProvider.getUriForFile(
            app,
            "${app.packageName}.fileprovider",
            file
          )
          setDataAndType(apkUri, "application/vnd.android.package-archive")
        } else {
          setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive")
        }
      }

      app.startActivity(intent)
    } catch (e: Exception) {
      Log.e(TAG, "安装 APK 失败", e)
    }
  }

}