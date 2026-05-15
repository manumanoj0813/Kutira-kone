package com.example.kutirakone.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kutirakone.data.Fabric
import com.example.kutirakone.databinding.ActivityAddFabricBinding
import com.example.kutirakone.util.FirebaseRefs
import java.util.UUID

class AddFabricActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddFabricBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFabricBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMaterialSpinner()

        binding.btnSave.setOnClickListener {
            validateAndSave()
        }
    }

    private fun setupMaterialSpinner() {
        val materials = listOf("Cotton", "Silk", "Wool")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, materials)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMaterial.adapter = adapter
    }

    private fun validateAndSave() {
        val size = binding.etSize.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val price = binding.etPrice.text.toString().trim()
        val material = binding.spinnerMaterial.selectedItem?.toString().orEmpty()
        val userId = FirebaseRefs.auth.currentUser?.uid.orEmpty()

        if (size.isBlank() || description.isBlank() || price.isBlank()) {
            toast("Please fill all fields")
            return
        }
        if (userId.isBlank()) {
            toast("User not logged in")
            return
        }

        binding.btnSave.isEnabled = false
        val fabric = Fabric(
            id = UUID.randomUUID().toString(),
            material = material,
            size = size,
            description = description,
            price = price,
            userId = userId,
            timestamp = System.currentTimeMillis()
        )
        saveFabricToFirestore(fabric)
    }

    private fun saveFabricToFirestore(fabric: Fabric) {
        FirebaseRefs.firestore.collection("fabrics")
            .document(fabric.id)
            .set(fabric)
            .addOnSuccessListener {
                toast("Fabric saved")
                finish()
            }
            .addOnFailureListener { e ->
                binding.btnSave.isEnabled = true
                toast(e.message ?: "Failed to save fabric")
            }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
