package com.hoang.appblock5min

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView

class AppListAdapter(
    private val context: Context,
    private val items: List<AppInfo>,
    private val onToggle: (AppInfo, Boolean) -> Unit
) : BaseAdapter() {

    private val inflater = LayoutInflater.from(context)

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): AppInfo = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    private class ViewHolder(view: View) {
        val icon: ImageView = view.findViewById(R.id.imgIcon)
        val label: TextView = view.findViewById(R.id.txtLabel)
        val toggle: Switch = view.findViewById(R.id.switchBlock)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder
        if (convertView == null) {
            view = inflater.inflate(R.layout.item_app, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val item = items[position]
        holder.icon.setImageDrawable(item.icon)
        holder.label.text = item.label

        // Tránh onCheckedChange bắn nhầm do view bị tái sử dụng
        holder.toggle.setOnCheckedChangeListener(null)
        holder.toggle.isChecked = item.isBlocked
        holder.toggle.setOnCheckedChangeListener { _, isChecked ->
            item.isBlocked = isChecked
            onToggle(item, isChecked)
        }

        return view
    }
}
