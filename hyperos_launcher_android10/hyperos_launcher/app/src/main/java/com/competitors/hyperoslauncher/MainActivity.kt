package com.competitors.hyperoslauncher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var homeRecycler: RecyclerView
    private lateinit var drawerRecycler: RecyclerView
    private lateinit var drawerLayout: LinearLayout
    private lateinit var searchInput: EditText

    private lateinit var homeAdapter: AppAdapter
    private lateinit var drawerAdapter: AppAdapter
    private var allApps: List<AppInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        homeRecycler = findViewById(R.id.homeRecyclerView)
        drawerRecycler = findViewById(R.id.drawerRecyclerView)
        drawerLayout = findViewById(R.id.drawerLayout)
        searchInput = findViewById(R.id.drawerSearchInput)

        homeRecycler.layoutManager = GridLayoutManager(this, 4)
        drawerRecycler.layoutManager = GridLayoutManager(this, 4)

        homeAdapter = AppAdapter(emptyList(), ::launchApp, ::openAppInfo)
        drawerAdapter = AppAdapter(emptyList(), ::launchApp, ::openAppInfo)

        homeRecycler.adapter = homeAdapter
        drawerRecycler.adapter = drawerAdapter

        loadInstalledApps()

        findViewById<View>(R.id.homeSearchBar).setOnClickListener { openDrawer(focusSearch = true) }
        findViewById<ImageButton>(R.id.dockDrawer).setOnClickListener { openDrawer(focusSearch = false) }
        findViewById<ImageButton>(R.id.closeDrawerBtn).setOnClickListener { closeDrawer() }
        findViewById<View>(R.id.drawerHandle).setOnClickListener { closeDrawer() }

        findViewById<ImageButton>(R.id.dockPhone).setOnClickListener {
            safeStart(Intent(Intent.ACTION_DIAL))
        }
        findViewById<ImageButton>(R.id.dockCamera).setOnClickListener {
            safeStart(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
        }
        findViewById<ImageButton>(R.id.dockSettings).setOnClickListener {
            safeStart(Intent(Settings.ACTION_SETTINGS))
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()?.lowercase().orEmpty()
                val filtered = if (query.isEmpty()) allApps else allApps.filter {
                    it.label.lowercase().contains(query)
                }
                drawerAdapter.updateList(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadInstalledApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = packageManager.queryIntentActivities(intent, 0)
        allApps = resolveInfos
            .filter { it.activityInfo.packageName != packageName }
            .map {
                AppInfo(
                    label = it.loadLabel(packageManager).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = it.loadIcon(packageManager)
                )
            }
            .sortedBy { it.label.lowercase() }

        homeAdapter.updateList(allApps.take(16))
        drawerAdapter.updateList(allApps)
    }

    private fun openDrawer(focusSearch: Boolean) {
        drawerLayout.visibility = View.VISIBLE
        if (focusSearch) {
            searchInput.requestFocus()
        }
    }

    private fun closeDrawer() {
        drawerLayout.visibility = View.GONE
        searchInput.setText("")
    }

    private fun launchApp(app: AppInfo) {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "Cannot open ${app.label}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAppInfo(app: AppInfo) {
        val infoIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${app.packageName}")
        }
        safeStart(infoIntent)
    }

    private fun safeStart(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Action unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (drawerLayout.visibility == View.VISIBLE) {
            closeDrawer()
        }
    }

    override fun onResume() {
        super.onResume()
        loadInstalledApps()
    }
}
