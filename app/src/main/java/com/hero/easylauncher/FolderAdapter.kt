package com.hero.easylauncher

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FolderAdapter(
    private val folders: List<FolderInfo>,
    private val onFolderClick: (FolderInfo) -> Unit
) : RecyclerView.Adapter<FolderAdapter.FolderViewHolder>() {

    class FolderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val previewGrid: GridLayout = view.findViewById(R.id.previewGrid)
        val label: TextView = view.findViewById(R.id.folderLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FolderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_folder, parent, false)
        return FolderViewHolder(view)
    }

    override fun onBindViewHolder(holder: FolderViewHolder, position: Int) {
        val folder = folders[position]
        holder.label.text = folder.name
        holder.previewGrid.removeAllViews()

        folder.apps.take(4).forEach { app ->
            val iv = ImageView(holder.itemView.context)
            iv.setImageDrawable(app.icon)
            val params = GridLayout.LayoutParams()
            params.width = dp(holder, 26)
            params.height = dp(holder, 26)
            params.setMargins(dp(holder, 2), dp(holder, 2), dp(holder, 2), dp(holder, 2))
            iv.layoutParams = params
            holder.previewGrid.addView(iv)
            iv.post { IconShaper.applySquircle(iv) }
        }

        holder.itemView.setOnClickListener { onFolderClick(folder) }
    }

    private fun dp(holder: FolderViewHolder, value: Int): Int {
        val density = holder.itemView.resources.displayMetrics.density
        return (value * density).toInt()
    }

    override fun getItemCount() = folders.size
}
