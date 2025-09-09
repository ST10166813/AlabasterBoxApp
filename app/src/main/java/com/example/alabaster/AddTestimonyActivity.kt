package com.example.alabaster

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream
import java.io.InputStream

class AddTestimonyActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etName2: EditText
    private lateinit var etDate: EditText
    private lateinit var etTestimony: EditText
    private lateinit var ivPreview: ImageView
    private lateinit var btnSelectImage: Button
    private lateinit var btnAdd: Button

    private lateinit var dbRef: DatabaseReference
    private var imageUri: Uri? = null
    private var encodedImage: String? = null

    companion object {
        private const val PICK_IMAGE_REQUEST = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_testimony)

        etName = findViewById(R.id.etName)
        etName2 = findViewById(R.id.etName2)
        etDate = findViewById(R.id.etDate)
        // Open DatePicker when clicking on the date field
        etDate.setOnClickListener {
            val calendar = java.util.Calendar.getInstance()
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH)
            val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)

            val datePicker = android.app.DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val dateString = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                    etDate.setText(dateString)
                },
                year,
                month,
                day
            )
            datePicker.show()
        }
        etTestimony = findViewById(R.id.etTestimony)
        ivPreview = findViewById(R.id.ivPreview)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnAdd = findViewById(R.id.btnAdd)

        dbRef = FirebaseDatabase.getInstance().getReference("testimonies")

        // Select image
        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
            }
            startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST)
        }

        // Save testimony
        btnAdd.setOnClickListener {
            saveTestimony()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data?.data != null) {
            imageUri = data.data
            ivPreview.setImageURI(imageUri)

            // Convert selected image to Base64 string
            val inputStream: InputStream? = contentResolver.openInputStream(imageUri!!)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            encodedImage = encodeImageToBase64(bitmap)
        }
    }

    private fun encodeImageToBase64(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val imageBytes: ByteArray = baos.toByteArray()
        return Base64.encodeToString(imageBytes, Base64.DEFAULT)
    }

    private fun saveTestimony() {
        val name = etName.text.toString().trim()
        val title = etName2.text.toString().trim()
        val date = etDate.text.toString().trim()
        val testimonyText = etTestimony.text.toString().trim()

        if (name.isEmpty() || title.isEmpty() || date.isEmpty() || testimonyText.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val testimonyId = dbRef.push().key!!

        val testimony = mapOf(
            "id" to testimonyId,
            "name" to name,
            "title" to title,
            "date" to date,
            "testimony" to testimonyText,
            "imageBase64" to (encodedImage ?: "") // save Base64 string (empty if no image)
        )

        dbRef.child(testimonyId).setValue(testimony)
            .addOnSuccessListener {
                Toast.makeText(this, "Testimony Added", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add testimony", Toast.LENGTH_SHORT).show()
            }
    }
}
