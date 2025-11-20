package com.afif157.myexpensetracker

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity(), TransaksiAdapter.OnItemActionClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TransaksiAdapter
    private var daftarTransaksi: MutableList<Transaksi> = mutableListOf()
    private lateinit var textViewTotalPengeluaran: TextView
    private lateinit var textViewEmpty: TextView
    private lateinit var fabTambah: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recycler_view_transaksi)
        textViewTotalPengeluaran = findViewById(R.id.text_view_total_pengeluaran)
        textViewEmpty = findViewById(R.id.text_view_empty)
        fabTambah = findViewById(R.id.fab_tambah)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TransaksiAdapter(this, daftarTransaksi, this)
        recyclerView.adapter = adapter

        fabTambah.setOnClickListener {
            val intent = Intent(this, TambahEditActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadDataAndUpdateUI()
    }

    private fun loadDataAndUpdateUI() {
        daftarTransaksi = DataManager.loadTransactions(this)
        adapter.updateData(daftarTransaksi)

        if (daftarTransaksi.isEmpty()) {
            textViewEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            textViewEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }

        updateTotal()
    }

    private fun updateTotal() {
        val total = daftarTransaksi.sumOf { it.getNominal() }
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        textViewTotalPengeluaran.text = formatRupiah.format(total)
    }

    override fun onEditClick(position: Int) {
        val transaksi = daftarTransaksi[position]
        val intent = Intent(this, TambahEditActivity::class.java)
        intent.putExtra(TambahEditActivity.EXTRA_TRANSACTION_ID, transaksi.getId())
        startActivity(intent)
    }

    override fun onDeleteClick(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Anda yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                daftarTransaksi.removeAt(position)
                DataManager.saveTransactions(this, daftarTransaksi)
                loadDataAndUpdateUI()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
