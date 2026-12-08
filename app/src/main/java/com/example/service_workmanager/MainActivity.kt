package com.example.service_workmanager

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkInfo
import com.example.service_workmanager.databinding.ActivityMainBinding
import com.example.service_workmanager.ui.theme.ContactAdapter
import com.example.service_workmanager.viewModel.ContactsState
import com.example.service_workmanager.viewModel.ContactsViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var binding: ActivityMainBinding

    val viewModel: ContactsViewModel by viewModels()

    val adapter = ContactAdapter()

    val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted -> if (granted) viewModel.getContacts() else null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(binding.root)
        binding = ActivityMainBinding.inflate(layoutInflater)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        observeState()

        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED

        when {
            hasPermission -> viewModel.getContacts()
            savedInstanceState == null -> permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }

    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    fun render(state: com.example.service_workmanager.viewModel.ContactsState) {
        binding.progressBar.isVisible = state is ContactsState.Loading

        if (state is ContactsState.Loaded) adapter.submitList(state.contacts)

        val message = when {
            state is ContactsState.Loaded && state.contacts.isEmpty() -> "No Contacts"
            else -> ""
        }

        binding.tvMessage.text = message
        binding.tvMessage.isVisible = true
    }
}
