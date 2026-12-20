package com.example.hanif_3tia.Module

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hanif_3tia.data.entity.VocabularyEntity
import com.example.hanif_3tia.databinding.ItemDictionaryBinding

class DictionaryAdapter(
    private var dictionaryList: List<VocabularyEntity>,
    private val onItemClick: (VocabularyEntity) -> Unit
) : RecyclerView.Adapter<DictionaryAdapter.DictionaryViewHolder>() {

    inner class DictionaryViewHolder(val binding: ItemDictionaryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DictionaryViewHolder {
        val binding = ItemDictionaryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DictionaryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DictionaryViewHolder, position: Int) {
        val item = dictionaryList[position]
        with(holder.binding) {
            tvWord.text = item.word
            tvMeaning.text = item.meaning
            tvExample.text = item.example
            tvPartOfSpeech.text = item.partOfSpeech
            tvMemorizedBadge.visibility = if (item.isMemorized) View.VISIBLE else View.GONE
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = dictionaryList.size

    fun updateData(newList: List<VocabularyEntity>) {
        dictionaryList = newList
        notifyDataSetChanged()
    }
}
