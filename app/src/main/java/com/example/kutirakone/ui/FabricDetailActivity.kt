package com.example.kutirakone.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.kutirakone.databinding.ActivityFabricDetailBinding
import com.example.kutirakone.util.FirebaseRefs

class FabricDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFabricDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFabricDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fabricId = intent.getStringExtra("fabricId")
        if (fabricId.isNullOrBlank()) {
            toast("Fabric not found")
            finish()
            return
        }

        fetchFabricDetails(fabricId)

        binding.btnRequest.setOnClickListener {
            toast("Request sent (demo)")
        }
    }

    private fun fetchFabricDetails(fabricId: String) {
        FirebaseRefs.firestore.collection("fabrics")
            .document(fabricId)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    toast("Fabric not available")
                    finish()
                    return@addOnSuccessListener
                }
                binding.ivFabric.load(doc.getString("imageUrl").orEmpty())
                binding.tvMaterial.text = doc.getString("material").orEmpty()
                binding.tvSize.text = "Size: ${doc.getString("size").orEmpty()}"
                binding.tvPrice.text = "Price / Swap: ${doc.getString("price").orEmpty()}"
                binding.tvDescription.text = doc.getString("description").orEmpty()
            }
            .addOnFailureListener { e ->
                toast(e.message ?: "Failed to load details")
                finish()
            }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
