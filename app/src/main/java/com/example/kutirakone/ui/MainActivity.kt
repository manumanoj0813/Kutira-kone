package com.example.kutirakone.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.kutirakone.R
import com.example.kutirakone.auth.LoginActivity
import com.example.kutirakone.data.Fabric
import com.example.kutirakone.databinding.ActivityMainBinding
import com.example.kutirakone.util.FirebaseRefs
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: FabricAdapter
    private var allFabrics: List<Fabric> = emptyList()
    private var selectedFilter: String = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (FirebaseRefs.auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupMaterialFilter()

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, UploadActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        fetchFabrics()
    }

    private fun setupRecyclerView() {
        adapter = FabricAdapter(mutableListOf()) { fabric ->
            val intent = Intent(this, FabricDetailActivity::class.java).apply {
                putExtra("fabricId", fabric.id)
            }
            startActivity(intent)
        }

        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter
    }

    private fun setupMaterialFilter() {
        val filters = listOf("All", "Cotton", "Silk", "Wool")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, filters)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilter.adapter = spinnerAdapter

        binding.spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFilter = filters[position]
                applyFilter()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun fetchFabrics() {
        FirebaseRefs.firestore.collection("fabrics")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                allFabrics = snapshot.documents.map { doc ->
                    Fabric(
                        id = doc.getString("id") ?: doc.id,
                        imageUrl = doc.getString("imageUrl").orEmpty(),
                        material = doc.getString("material").orEmpty(),
                        size = doc.getString("size").orEmpty(),
                        description = doc.getString("description").orEmpty(),
                        price = doc.getString("price").orEmpty(),
                        userId = doc.getString("userId").orEmpty(),
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                }
                applyFilter()
            }
            .addOnFailureListener { e ->
                toast(e.message ?: "Failed to load fabrics")
            }
    }

    private fun applyFilter() {
        val filtered = if (selectedFilter == "All") {
            allFabrics
        } else {
            allFabrics.filter { it.material.equals(selectedFilter, ignoreCase = true) }
        }
        adapter.updateData(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                FirebaseRefs.auth.signOut()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
