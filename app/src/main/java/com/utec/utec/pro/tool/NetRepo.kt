package com.utec.utec.pro.tool

import android.util.Log
import com.utec.utec.pro.db.bean.KvDo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * @description
 * @author: Created jiangjiwei in 2024/12/3 16:12
 */
class NetRepo {
  companion object {
    private const val TAG = "NetRepo"
    suspend fun fetchRemoteKvList(): MutableList<KvDo> {
      return withContext(Dispatchers.IO) {
        val list = try {
          val url = "https://py-service.flyooo.uk/uhome_provider/config"
          val connection = URL(url).openConnection() as HttpURLConnection
          connection.requestMethod = "GET"
          connection.connectTimeout = 8000
          connection.readTimeout = 8000
          connection.connect()
          val responseCode = connection.responseCode
          val list = mutableListOf<KvDo>()
          if (responseCode != HttpURLConnection.HTTP_OK) {
            return@withContext list
          }
          val inputStream = connection.inputStream
          val reader = BufferedReader(InputStreamReader(inputStream))
          val response = StringBuilder()
          var line: String?
          while (reader.readLine().also { line = it } != null) {
            response.append(line)
          }
          reader.close()
          inputStream.close()
          connection.disconnect()
          val json = response.toString()
          Log.d(TAG, "json $json");
          val kvArray = JSONArray(json)
          for (i in 0 until kvArray.length()) {
            val kv = kvArray.getJSONObject(i)
            val key = kv.getString("key")
            val value = kv.getString("value")
            val desc = kv.getString("description")
            val enable = kv.getBoolean("enable")
            val type = kv.getString("type")
            list.add(KvDo(key, value, type, desc, enable))
          }
          Log.d(TAG, "list size ${list.size}");
          list
        } catch (e: Exception) {
          e.printStackTrace()
          mutableListOf()
        }
        return@withContext list
      }
    }
  }
}