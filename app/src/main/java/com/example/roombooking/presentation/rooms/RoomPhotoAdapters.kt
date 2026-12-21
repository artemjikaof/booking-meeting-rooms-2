package com.example.roombooking.presentation.rooms

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.roombooking.databinding.ItemRoomPhotoBinding
import com.example.roombooking.databinding.ItemRoomPhotoEditBinding
import java.io.File

private object PathDiff : DiffUtil.ItemCallback<String>() {
    override fun areItemsTheSame(a: String, b: String) = a == b
    override fun areContentsTheSame(a: String, b: String) = a == b
}

/** Галерея фотографий в карточке помещения. */
class RoomPhotoAdapter : ListAdapter<String, RoomPhotoAdapter.VH>(PathDiff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemRoomPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class VH(private val b: ItemRoomPhotoBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(path: String) {
            Glide.with(b.ivPhoto).load(File(path)).centerCrop().into(b.ivPhoto)
        }
    }
}

/** Миниатюры фотографий в форме помещения: у каждой есть крестик для удаления. */
class RoomPhotoEditAdapter(
    private val onRemove: (String) -> Unit
) : ListAdapter<String, RoomPhotoEditAdapter.VH>(PathDiff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemRoomPhotoEditBinding.inflate(LayoutInflater.from(parent.context), parent, false), onRemove)

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class VH(
        private val b: ItemRoomPhotoEditBinding,
        private val onRemove: (String) -> Unit
    ) : RecyclerView.ViewHolder(b.root) {
        fun bind(path: String) {
            Glide.with(b.ivPhoto).load(File(path)).centerCrop().into(b.ivPhoto)
            b.btnRemove.setOnClickListener { onRemove(path) }
        }
    }
}
