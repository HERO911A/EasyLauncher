package com.hero.easylauncher

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val folderGrid = findViewById<RecyclerView>(R.id.folderGrid)
        folderGrid.layoutManager = GridLayoutManager(this, 4)
        loadFolders(folderGrid)

        val dockGrid = findViewById<RecyclerView>(R.id.dockGrid)
        dockGrid.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        try {
            dockGrid.adapter = AppAdapter(DockHelper.getDockApps(this)) { app ->
                launchApp(app.packageName)
            }
        } catch (e: Exception) {
            // dock is a nice-to-have; never let it take the home screen down with it
        }

        try {
            startLockScreenService()
        } catch (e: Exception) {
            // lock screen is optional - a failure here (missing permission, OEM
            // restriction, etc.) must never crash the launcher itself
        }
    }

    private fun startLockScreenService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }
        val serviceIntent = Intent(this, ScreenListenerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun loadFolders(recyclerView: RecyclerView) {
        // Scanning + categorizing runs on a background thread since it touches
        // PackageManager for every installed app (can be slow on some devices).
        Thread {
            try {
                val categorizer = AppCategorizer(this)
                val folders = categorizer.buildFolders()

                runOnUiThread {
                    recyclerView.adapter = FolderAdapter(folders) { folder ->
                        showFolderDialog(folder)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    android.widget.Toast.makeText(
                        this,
                        "فشل تحميل التطبيقات: ${e.message}",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }

    private fun showFolderDialog(folder: FolderInfo) {
        val dialog = Dialog(this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
        dialog.setContentView(R.layout.dialog_folder_apps)

        dialog.findViewById<TextView>(R.id.folderTitle).text = folder.name

        val grid = dialog.findViewById<RecyclerView>(R.id.appGrid)
        grid.layoutManager = GridLayoutManager(this, 3)
        grid.adapter = AppAdapter(folder.apps) { app ->
            launchApp(app.packageName)
            dialog.dismiss()
        }

        // tapping the dimmed area outside the card closes the folder, like iOS
        dialog.findViewById<android.widget.FrameLayout>(R.id.folderRoot).setOnClickListener { dialog.dismiss() }
        dialog.findViewById<android.widget.LinearLayout>(R.id.folderCard).setOnClickListener { /* absorb tap */ }

        dialog.show()
    }

    private fun launchApp(packageName: String) {
        val pm: PackageManager = packageManager
        val intent = pm.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            startActivity(intent)
        }
    }

    // Make the back button behave like the Home button instead of closing the launcher
    override fun onBackPressed() {
        // no-op: a launcher shouldn't exit on back press
    }
}
