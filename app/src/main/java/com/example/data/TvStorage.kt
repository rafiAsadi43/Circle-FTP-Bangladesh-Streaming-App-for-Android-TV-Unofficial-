package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class TvStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("circle_tv_prefs", Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_PRIMARY_URL = "http://new.circleftp.net/"

        val DEFAULT_SERVERS = listOf(
            ServerPreset(
                id = "new_circleftp",
                name = "CircleFTP New Portal",
                url = "http://new.circleftp.net/",
                description = "Primary high-speed streaming portal (BDIX)",
                isDefault = true
            ),
            ServerPreset(
                id = "classic_circleftp",
                name = "CircleFTP Classic",
                url = "http://circleftp.net/",
                description = "Original directory and web server"
            ),
            ServerPreset(
                id = "ip_primary",
                name = "Circle Direct IP 15.1.1.1",
                url = "http://15.1.1.1/",
                description = "Direct internal subnet gateway IP"
            ),
            ServerPreset(
                id = "ip_secondary",
                name = "Circle Direct IP 15.1.1.4",
                url = "http://15.1.1.4/",
                description = "Direct secondary media stream IP"
            ),
            ServerPreset(
                id = "emby_circleftp",
                name = "Circle Emby TV Portal",
                url = "http://emby.circleftp.net:8096/",
                description = "Emby media server frontend"
            )
        )

        val CATEGORIES = listOf(
            QuickCategory(
                id = "hollywood",
                title = "Hollywood Movies",
                subtitle = "English 1080p / 4K Movies",
                path = "http://new.circleftp.net/",
                iconKey = "movie",
                badge = "4K / HD"
            ),
            QuickCategory(
                id = "bangla",
                title = "Bangla Cinema",
                subtitle = "Bengali Movies, Natok & Telefilms",
                path = "http://new.circleftp.net/",
                iconKey = "theater",
                badge = "Local"
            ),
            QuickCategory(
                id = "bollywood",
                title = "Bollywood & South",
                subtitle = "Hindi Movies & Dual Audio Dubbed",
                path = "http://new.circleftp.net/",
                iconKey = "stars",
                badge = "Trending"
            ),
            QuickCategory(
                id = "series",
                title = "TV & Web Series",
                subtitle = "Complete Seasons & Latest Episodes",
                path = "http://new.circleftp.net/",
                iconKey = "tv",
                badge = "Series"
            ),
            QuickCategory(
                id = "animation",
                title = "Animation & Anime",
                subtitle = "Animated Features & Anime Series",
                path = "http://new.circleftp.net/",
                iconKey = "animation",
                badge = "Kids & All"
            ),
            QuickCategory(
                id = "games_software",
                title = "Software & Games",
                subtitle = "PC Games, Utilities & Repacks",
                path = "http://new.circleftp.net/",
                iconKey = "download",
                badge = "FTP Files"
            )
        )
    }

    var activeServerUrl: String
        get() = prefs.getString("active_server_url", DEFAULT_PRIMARY_URL) ?: DEFAULT_PRIMARY_URL
        set(value) {
            prefs.edit().putString("active_server_url", value).apply()
        }

    var cursorSpeedMultiplier: Float
        get() = prefs.getFloat("cursor_speed", 1.35f)
        set(value) {
            prefs.edit().putFloat("cursor_speed", value).apply()
        }

    var defaultBrowserMode: BrowserControlMode
        get() {
            val mode = prefs.getString("browser_mode", BrowserControlMode.YOUTUBE_TV.name)
            return try {
                BrowserControlMode.valueOf(mode ?: BrowserControlMode.YOUTUBE_TV.name)
            } catch (e: Exception) {
                BrowserControlMode.YOUTUBE_TV
            }
        }
        set(value) {
            prefs.edit().putString("browser_mode", value.name).apply()
        }

    var tvZoomPercent: Int
        get() = prefs.getInt("tv_zoom_percent", 75) // 75% default for 55" TVs
        set(value) {
            prefs.edit().putInt("tv_zoom_percent", value).apply()
        }

    var lastVisitedUrl: String
        get() = prefs.getString("last_visited_url", activeServerUrl) ?: activeServerUrl
        set(value) {
            prefs.edit().putString("last_visited_url", value).apply()
        }

    fun getBookmarks(): List<BookmarkItem> {
        val raw = prefs.getString("saved_bookmarks", null) ?: return getInitialBookmarks()
        val list = mutableListOf<BookmarkItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    BookmarkItem(
                        id = obj.optString("id", "${System.currentTimeMillis()}_$i"),
                        title = obj.getString("title"),
                        url = obj.getString("url"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (e: Exception) {
            return getInitialBookmarks()
        }
        return list
    }

    fun addBookmark(title: String, url: String) {
        val current = getBookmarks().filterNot { it.url == url }.toMutableList()
        current.add(0, BookmarkItem(id = "${System.currentTimeMillis()}", title = title, url = url))
        saveBookmarks(current.take(50))
    }

    fun removeBookmark(url: String) {
        val current = getBookmarks().filterNot { it.url == url }
        saveBookmarks(current)
    }

    private fun saveBookmarks(list: List<BookmarkItem>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("url", item.url)
            obj.put("timestamp", item.timestamp)
            array.put(obj)
        }
        prefs.edit().putString("saved_bookmarks", array.toString()).apply()
    }

    private fun getInitialBookmarks(): List<BookmarkItem> {
        return listOf(
            BookmarkItem("1", "CircleFTP Home", "http://new.circleftp.net/"),
            BookmarkItem("2", "CircleFTP Mirror (circleftp.net)", "http://circleftp.net/"),
            BookmarkItem("3", "Emby Media Portal", "http://emby.circleftp.net:8096/"),
            BookmarkItem("4", "Direct IP 15.1.1.1", "http://15.1.1.1/")
        )
    }

    fun getHistory(): List<HistoryItem> {
        val raw = prefs.getString("saved_history", null) ?: return emptyList()
        val list = mutableListOf<HistoryItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.optString("id", "$i"),
                        title = obj.getString("title"),
                        url = obj.getString("url"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return list
    }

    fun addHistory(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:") || url.startsWith("data:")) return
        val current = getHistory().filterNot { it.url == url }.toMutableList()
        current.add(0, HistoryItem(id = "${System.currentTimeMillis()}", title = title, url = url))
        saveHistory(current.take(40))
    }

    fun clearHistory() {
        prefs.edit().remove("saved_history").apply()
    }

    private fun saveHistory(list: List<HistoryItem>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("url", item.url)
            obj.put("timestamp", item.timestamp)
            array.put(obj)
        }
        prefs.edit().putString("saved_history", array.toString()).apply()
    }
}
