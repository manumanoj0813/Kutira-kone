package com.example.kutirakone.ui

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.kutirakone.data.Fabric
import com.example.kutirakone.databinding.ActivityUploadBinding
import com.example.kutirakone.util.FirebaseRefs
import java.util.UUID

class UploadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUploadBinding
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
        binding.ivPreview.setImageURI(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMaterialSpinner()

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnUpload.setOnClickListener {
            validateAndUpload()
        }
    }

    private fun setupMaterialSpinner() {
        val materials = listOf("Cotton", "Silk", "Wool")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, materials)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMaterial.adapter = adapter
    }

    private fun validateAndUpload() {
        val imageUri = selectedImageUri
        if (imageUri == null) {
            toast("Please select an image")
            return
        }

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

        binding.btnUpload.isEnabled = false
        uploadImageAndSaveFabric(imageUri, material, size, description, price, userId)
    }

    private fun uploadImageAndSaveFabric(
        imageUri: Uri,
        material: String,
        size: String,
        description: String,
        price: String,
        userId: String
    ) {
        val fabricId = UUID.randomUUID().toString()
        val imageRef = FirebaseRefs.storage.reference.child("fabric_images/$fabricId.jpg")

        imageRef.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                imageRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                val fabric = Fabric(
                    id = fabricId,
                    imageUrl = downloadUri.toString(),
                    material = material,
                    size = size,
                    description = description,
                    price = price,
                    userId = userId,
                    timestamp = System.currentTimeMillis()
                )
                saveFabricToFirestore(fabric)
            }
            .addOnFailureListener { e ->
                binding.btnUpload.isEnabled = true
                toast(e.message ?: "Image upload failed")
            }
    }

    private fun saveFabricToFirestore(fabric: Fabric) {
        FirebaseRefs.firestore.collection("fabrics")
            .document(fabric.id)
            .set(fabric)
            .addOnSuccessListener {
                toast("Fabric uploaded successfully")
                finish()
            }
            .addOnFailureListener { e ->
                binding.btnUpload.isEnabled = true
                toast(e.message ?: "Failed to save fabric details")
            }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
