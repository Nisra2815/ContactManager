package com.example.contactmanager.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.contactmanager.R;
import com.example.contactmanager.adapters.ViewPagerAdapter;
import com.example.contactmanager.databinding.ActivityMainBinding;
import com.example.contactmanager.utils.BackupManager;
import com.example.contactmanager.viewmodel.ContactViewModel;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * CLEAN SIMPLE VERSION
 */
public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private ActivityMainBinding binding;
    private ContactViewModel viewModel;
    private ViewPagerAdapter viewPagerAdapter;
    private BackupManager backupManager;

    private final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_SMS
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        backupManager = new BackupManager(this);

        checkAndRequestPermissions();
        setupViewPager();
        setupSearch();

        binding.fabAddContact.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditContactActivity.class);
            startActivity(intent);
        });
    }

    private void setupViewPager() {
        viewPagerAdapter = new ViewPagerAdapter(this);
        binding.viewPager.setAdapter(viewPagerAdapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("All");
                            tab.setIcon(R.drawable.ic_contacts);
                            break;
                        case 1:
                            tab.setText("Favorites");
                            tab.setIcon(R.drawable.ic_star);
                            break;
                        case 2:
                            tab.setText("Blocked");
                            tab.setIcon(R.drawable.ic_block);
                            break;
                        case 3:
                            tab.setText("Dialer");
                            tab.setIcon(R.drawable.ic_dialpad);
                            break;
                    }
                }).attach();
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (viewPagerAdapter != null) {
                    viewPagerAdapter.filterContacts(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_backup) {
            showBackupDialog();
            return true;
        } else if (id == R.id.action_restore) {
            performRestore();
            return true;
        } else if (id == R.id.action_sync) {
            Toast.makeText(this, "Use Backup/Restore for local storage", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showBackupDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Backup Contacts")
                .setMessage("Choose format:")
                .setPositiveButton("JSON", (dialog, which) -> performBackup("json"))
                .setNegativeButton("CSV", (dialog, which) -> performBackup("csv"))
                .show();
    }

    private void performBackup(String format) {
        Toast.makeText(this, "Creating backup...", Toast.LENGTH_SHORT).show();
        backupManager.backupContacts(format, success -> {
            runOnUiThread(() -> {
                if (success) {
                    Toast.makeText(MainActivity.this, "Backup created!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Backup failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void performRestore() {
        Toast.makeText(this, "Restoring...", Toast.LENGTH_SHORT).show();
        backupManager.restoreContacts(success -> {
            runOnUiThread(() -> {
                if (success) {
                    Toast.makeText(MainActivity.this, "Restored!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Restore failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean allGranted = true;
            for (String permission : REQUIRED_PERMISSIONS) {
                if (ContextCompat.checkSelfPermission(this, permission)
                        != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (!allGranted) {
                ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (!allGranted) {
                Toast.makeText(this, "Please grant all permissions", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}