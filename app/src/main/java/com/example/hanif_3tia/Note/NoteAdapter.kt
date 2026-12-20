package com.example.hanif_3tia.Note

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hanif_3tia.data.model.StudyNoteDto
import com.example.hanif_3tia.databinding.ItemNoteBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class NoteAdapter(
    private val notes: List<StudyNoteDto>,
    private val onEdit: (StudyNoteDto) -> Unit,
    private val onDelete: (StudyNoteDto) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        with(holder.binding) {
            tvTitle.text = note.title
            tvContent.text = note.content
            tvCategory.text = note.category
            tvDate.text = if (!note.createdAt.isNullOrBlank()) {
                "Dibuat: ${note.createdAt.take(10)}"
            } else {
                "Tersimpan di Supabase"
            }

            root.setOnClickListener {
                onEdit(note)
            }

            btnDelete.setOnClickListener {
                MaterialAlertDialogBuilder(holder.itemView.context)
                    .setTitle("Hapus Catatan")
                    .setMessage("Yakin ingin menghapus catatan \"${note.title}\"?")
                    .setPositiveButton("Ya") { _, _ -> onDelete(note) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    override fun getItemCount(): Int = notes.size
}
