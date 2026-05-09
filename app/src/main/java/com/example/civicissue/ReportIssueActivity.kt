package com.example.civicissue

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Geocoder
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class ReportIssueActivity : AppCompatActivity() {

    data class Lang(
        val title: String,
        val issueType: String,
        val description: String,
        val hint: String,
        val attach: String,
        val gallery: String,
        val camera: String,
        val location: String,
        val submit: String,
        val issues: List<String>,
        val date: String? = null,
        val time: String? = null,
    )

    private val langs = mapOf(
        "en" to Lang(
            "Report Issue", "Issue Type", "Description", "Describe the issue...",
            "Attach Image", "Gallery", "Camera", "Detect Location", "Submit",
            listOf("Select Issue", "Water", "Electricity", "Road", "Garbage","Other")
        ),
        "hi" to Lang(
            "समस्या दर्ज करें", "समस्या प्रकार", "विवरण", "समस्या लिखें...",
            "छवि जोड़ें", "गैलरी", "कैमरा", "स्थान पता करें", "सबमिट",
            listOf("चुनें", "पानी", "बिजली", "सड़क", "कचरा")
        ),
        "ta" to Lang(
            "பிரச்சினையை தெரிவிக்கவும்", "பிரச்சினை வகை", "விளக்கம்", "எழுதவும்...",
            "படம்", "கேலரி", "கேமரா", "இடம்", "சமர்ப்பிக்கவும்",
            listOf("தேர்வு", "தண்ணீர்", "மின்சாரம்", "சாலை", "குப்பை")
        ),
        "te" to Lang(
            "సమస్యను నివేదించండి", "సమస్య రకం", "వివరణ", "వ్రాయండి...",
            "చిత్రం", "గ్యాలరీ", "కెమెరా", "లోకేషన్", "సమర్పించండి",
            listOf("ఎంచుకోండి", "నీరు", "విద్యుత్", "రోడ్", "చెత్త")
        ),
        "kn" to Lang(
            "ಸಮಸ್ಯೆಯನ್ನು ವರದಿ ಮಾಡಿ", "ಸಮಸ್ಯೆ ಪ್ರಕಾರ", "ವಿವರಣೆ", "ಬರೆಯಿರಿ...",
            "ಚಿತ್ರ", "ಗ್ಯಾಲರಿ", "ಕ್ಯಾಮೆರಾ", "ಸ್ಥಳ", "ಸಲ್ಲಿಸಿ",
            listOf("ಆಯ್ಕೆ", "ನೀರು", "ವಿದ್ಯುತ್", "ರಸ್ತೆ", "ಕಸ")
        )
    )

    private var currentLang = "en"

    private lateinit var titleText: TextView
    private lateinit var description: EditText
    private lateinit var locationText: TextView
    private lateinit var imageView: ImageView

    private lateinit var galleryBtn: Button
    private lateinit var cameraBtn: Button
    private lateinit var locationBtn: Button
    private lateinit var submitBtn: Button
    private lateinit var micBtn: ImageView

    private lateinit var issueSpinner: Spinner
    private lateinit var langSpinner: Spinner

    private val PICK = 1
    private val CAMERA = 2
    private val VOICE = 3

    // 🔥 NEW (ONLY ADDITION)
    private var lat: Double = 0.0
    private var lng: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_issue)

        titleText = findViewById(R.id.titleText)
        description = findViewById(R.id.description)
        locationText = findViewById(R.id.locationText)
        imageView = findViewById(R.id.imageView)

        galleryBtn = findViewById(R.id.galleryBtn)
        cameraBtn = findViewById(R.id.cameraBtn)
        locationBtn = findViewById(R.id.locationBtn)
        submitBtn = findViewById(R.id.submitBtn)
        micBtn = findViewById(R.id.micBtn)

        issueSpinner = findViewById(R.id.issueSpinner)
        langSpinner = findViewById(R.id.langSpinner)

        setupLanguage()
        updateUI()

        micBtn.setOnClickListener {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            startActivityForResult(i, VOICE)
        }

        galleryBtn.setOnClickListener {
            val i = Intent(Intent.ACTION_PICK)
            i.type = "image/*"
            startActivityForResult(i, PICK)
        }

        cameraBtn.setOnClickListener {
            val i = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(i, CAMERA)
        }

        locationBtn.setOnClickListener {
            getLocation()
        }

        submitBtn.setOnClickListener {

            val issue = issueSpinner.selectedItem.toString()
            val address = locationText.text.toString()
            val desc = description.text.toString()

            val sdfDate = java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val sdfTime = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())

            val currentDate = sdfDate.format(Date())
            val currentTime = sdfTime.format(Date())

            
            if (lat == 0.0 || lng == 0.0) {
                Toast.makeText(this, "Please detect location first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val db = FirebaseDatabase.getInstance().getReference("Complaints")
            val complaintId = db.push().key!!

            val complaint = Complaint(
                issueType = issue,
                description = desc,
                location = address,
                image = "no_image",
                status = "Pending",
                date = currentDate,
                time = currentTime,


                latitude = lat,
                longitude = lng
            )

            db.child(complaintId).setValue(complaint)
                .addOnSuccessListener {
                    Toast.makeText(this, "Complaint Stored in Firebase ✅", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed ❌", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateUI() {
        val L = langs[currentLang]!!

        titleText.text = L.title
        description.hint = L.hint
        galleryBtn.text = L.gallery
        cameraBtn.text = L.camera
        locationBtn.text = L.location
        submitBtn.text = L.submit

        issueSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            L.issues
        )
    }

    private fun setupLanguage() {
        val list = listOf("English","Hindi","Tamil","Telugu","Kannada")

        langSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            list
        )

        langSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            var first = true

            override fun onItemSelected(p: AdapterView<*>, v: android.view.View?, pos: Int, id: Long) {
                if (first) {
                    first = false
                    return
                }

                currentLang = when(pos){
                    1 -> "hi"
                    2 -> "ta"
                    3 -> "te"
                    4 -> "kn"
                    else -> "en"
                }

                updateUI()
            }

            override fun onNothingSelected(p: AdapterView<*>) {}
        }
    }

    private fun getLocation() {
        val client = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }

        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener {
                if (it != null) {

                    // 🔥 ONLY ADDITION
                    lat = it.latitude
                    lng = it.longitude

                    val geo = Geocoder(this, Locale.getDefault())
                    val list = geo.getFromLocation(lat, lng, 1)

                    if (!list.isNullOrEmpty()) {
                        locationText.text = list[0].getAddressLine(0)
                    }
                }
            }
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)

        if (req == VOICE && res == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            description.setText(result?.get(0))
        }

        if (req == PICK && res == Activity.RESULT_OK) {
            imageView.setImageURI(data?.data)
        }

        if (req == CAMERA && res == Activity.RESULT_OK) {
            val bmp = data?.extras?.get("data") as? Bitmap
            imageView.setImageBitmap(bmp)
        }
    }
}