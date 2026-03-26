package com.example.contact_app_recycler_view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AllContactsActivity : AppCompatActivity(), ContactAdapter.OnContactActionListener {
    private lateinit var recyclerViewContacts: RecyclerView
    private lateinit var searchBar: EditText
    private lateinit var filterSpinner: Spinner
    private lateinit var sortSpinner: Spinner
    private lateinit var layoutToggleBtn: Button
    private lateinit var backBtn: Button

    private lateinit var contactAdapter: ContactAdapter
    private val contactList = mutableListOf<Contact>()
    private val filteredContactList = mutableListOf<Contact>()
    
    private var isGridLayout = false
    private var searchQuery = ""
    
    private var lastClickedPosition: Int = -1

    // For image picking
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            if (lastClickedPosition != -1) {
                try {
                    contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (e: Exception) {
                    // Handle cases where persistable permission isn't available
                }
                
                val contact = filteredContactList[lastClickedPosition]
                contact.profilePictureUri = it.toString()
                
                // Also update in the main list
                val mainIndex = contactList.indexOf(contact)
                if (mainIndex != -1) {
                    contactList[mainIndex].profilePictureUri = it.toString()
                }
                
                contactAdapter.notifyItemChanged(lastClickedPosition)
                lastClickedPosition = -1
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_all_contacts)

        initializeViews()
        setupRecyclerView()
        setupListeners()
        loadContactsFromIntent()
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initializeViews() {
        recyclerViewContacts = findViewById(R.id.recyclerViewAllContacts)
        searchBar = findViewById(R.id.searchBar)
        filterSpinner = findViewById(R.id.filterSpinner)
        sortSpinner = findViewById(R.id.sortSpinner)
        layoutToggleBtn = findViewById(R.id.btnLayoutToggle)
        backBtn = findViewById(R.id.btnBack)
    }

    private fun setupRecyclerView() {
        contactAdapter = ContactAdapter(filteredContactList, this, isGridLayout)
        recyclerViewContacts.adapter = contactAdapter
        updateLayoutManager()
    }

    private fun setupListeners() {
        // Search functionality
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                applyFiltersAndSort()
            }
            
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter functionality
        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFiltersAndSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Sort functionality
        sortSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFiltersAndSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        // Layout toggle button
        layoutToggleBtn.setOnClickListener {
            isGridLayout = !isGridLayout
            // Recreate adapter with new layout type
            contactAdapter = ContactAdapter(filteredContactList, this, isGridLayout)
            recyclerViewContacts.adapter = contactAdapter
            updateLayoutManager()
            layoutToggleBtn.text = if (isGridLayout) "Switch to List" else "Switch to Grid"
        }

        // Back button
        backBtn.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putParcelableArrayListExtra("updatedContacts", ArrayList(contactList))
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun loadContactsFromIntent() {
        val receivedContacts = intent.getParcelableArrayListExtra<Contact>("contacts")
        if (receivedContacts != null) {
            contactList.clear()
            contactList.addAll(receivedContacts)
            applyFiltersAndSort()
        }
    }

    private fun applyFiltersAndSort() {
        filteredContactList.clear()
        
        // Apply search filter
        val searchFiltered = if (searchQuery.isEmpty()) {
            contactList
        } else {
            contactList.filter { contact ->
                when (filterSpinner.selectedItemPosition) {
                    1 -> contact.name.contains(searchQuery, ignoreCase = true)
                    2 -> contact.phone.contains(searchQuery, ignoreCase = true)
                    else -> contact.name.contains(searchQuery, ignoreCase = true) || 
                            contact.phone.contains(searchQuery, ignoreCase = true)
                }
            }
        }

        // Apply sorting
        val sorted = when (sortSpinner.selectedItemPosition) {
            1 -> searchFiltered.sortedByDescending { it.name }  // Name descending
            2 -> searchFiltered.sortedBy { it.phone }            // Phone ascending
            3 -> searchFiltered.sortedByDescending { it.phone }  // Phone descending
            else -> searchFiltered.sortedBy { it.name }          // Name ascending (default)
        }

        filteredContactList.addAll(sorted)
        contactAdapter.notifyDataSetChanged()
    }

    private fun updateLayoutManager() {
        recyclerViewContacts.layoutManager = if (isGridLayout) {
            GridLayoutManager(this, 2)
        } else {
            LinearLayoutManager(this)
        }
    }

    override fun onItemClick(position: Int) {
        val contact = filteredContactList[position]
        Toast.makeText(
            this,
            "Contact: ${contact.name}\nPhone: ${contact.phone}",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onEditClick(position: Int) {
        val contact = filteredContactList[position]
        val indexInContactList = contactList.indexOf(contact)
        showEditDialog(indexInContactList)
    }

    override fun onDeleteClick(position: Int) {
        val contact = filteredContactList[position]
        val indexInContactList = contactList.indexOf(contact)
        showDeleteDialog(indexInContactList)
    }

    override fun onProfilePicClick(position: Int) {
        lastClickedPosition = position
        pickImageLauncher.launch("image/*")
    }

    private fun showEditDialog(position: Int) {
        val contact = contactList[position]
        val dialogView = layoutInflater.inflate(R.layout.activity_dialog_edit_item, null)
        val etName = dialogView.findViewById<EditText>(R.id.etEditName)
        val etPhone = dialogView.findViewById<EditText>(R.id.etEditPhone)

        etName.setText(contact.name)
        etPhone.setText(contact.phone)

        AlertDialog.Builder(this)
            .setTitle("Edit Contact")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val updatedName = etName.text.toString().trim()
                val updatedPhone = etPhone.text.toString().trim()

                if (updatedName.isNotEmpty() && updatedPhone.isNotEmpty()) {
                    contact.name = updatedName
                    contact.phone = updatedPhone
                    applyFiltersAndSort()
                    Toast.makeText(this, "Contact updated", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteDialog(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Contact")
            .setMessage("Are you sure you want to delete this contact?")
            .setPositiveButton("Yes") { _, _ ->
                contactList.removeAt(position)
                applyFiltersAndSort()
                Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }

    // Make Contact class Parcelable compatible
    companion object {
        const val RESULT_CODE = 101
    }
}
