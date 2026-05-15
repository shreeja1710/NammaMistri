package com.nammamistri;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.nammamistri.db.AppDatabase;
import com.nammamistri.db.SitePhoto;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhotosFragment extends Fragment {

    private GridView                gridView;
    private PhotoGridAdapter        gridAdapter;
    private final ArrayList<SitePhoto> photos = new ArrayList<>();
    private AppDatabase             db;
    private final ExecutorService   exec = Executors.newSingleThreadExecutor();
    private String                  currentPhotoPath;

    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && currentPhotoPath != null) {
                        savePhotoToDB(currentPhotoPath);
                    }
                });

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            // Save URI string as path (will use ContentResolver to load)
                            savePhotoToDB(uri.toString());
                        }
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_photos, container, false);

        db = AppDatabase.getInstance(requireContext());

        Button btnCamera  = view.findViewById(R.id.btnCamera);
        Button btnGallery = view.findViewById(R.id.btnGallery);
        gridView          = view.findViewById(R.id.gridPhotos);

        gridAdapter = new PhotoGridAdapter();
        gridView.setAdapter(gridAdapter);

        btnCamera.setOnClickListener(v -> openCamera());
        btnGallery.setOnClickListener(v -> openGallery());

        gridView.setOnItemLongClickListener((parent, v, pos, id) -> {
            SitePhoto toDelete = photos.get(pos);
            exec.execute(() -> {
                db.sitePhotoDao().delete(toDelete);
                requireActivity().runOnUiThread(() -> {
                    loadPhotos();
                    Toast.makeText(requireContext(), "Photo removed", Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        });

        loadPhotos();
        return view;
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            File photoFile = createImageFile();
            if (photoFile != null) {
                Uri photoUri = FileProvider.getUriForFile(requireContext(),
                        requireContext().getPackageName() + ".fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                cameraLauncher.launch(intent);
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private File createImageFile() {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File f = File.createTempFile("SITE_" + stamp, ".jpg", dir);
            currentPhotoPath = f.getAbsolutePath();
            return f;
        } catch (IOException e) {
            return null;
        }
    }

    private void savePhotoToDB(String path) {
        exec.execute(() -> {
            SitePhoto sp = new SitePhoto();
            sp.filePath  = path;
            sp.caption   = "Site Photo";
            sp.timestamp = System.currentTimeMillis();
            db.sitePhotoDao().insert(sp);
            requireActivity().runOnUiThread(this::loadPhotos);
        });
    }

    private void loadPhotos() {
        exec.execute(() -> {
            List<SitePhoto> list = db.sitePhotoDao().getAll();
            requireActivity().runOnUiThread(() -> {
                photos.clear();
                photos.addAll(list);
                gridAdapter.notifyDataSetChanged();
            });
        });
    }

    // ── Inner adapter ──────────────────────────────────────────────────────────
    private class PhotoGridAdapter extends BaseAdapter {
        @Override public int getCount()              { return photos.size(); }
        @Override public Object getItem(int pos)     { return photos.get(pos); }
        @Override public long getItemId(int pos)     { return photos.get(pos).id; }

        @Override
        public View getView(int pos, View convertView, ViewGroup parent) {
            ImageView iv;
            if (convertView instanceof ImageView) {
                iv = (ImageView) convertView;
            } else {
                iv = new ImageView(requireContext());
                iv.setLayoutParams(new GridView.LayoutParams(280, 280));
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setPadding(4, 4, 4, 4);
            }

            String path = photos.get(pos).filePath;
            try {
                if (path.startsWith("content://")) {
                    Uri uri = Uri.parse(path);
                    Bitmap bmp = MediaStore.Images.Media.getBitmap(
                            requireContext().getContentResolver(), uri);
                    iv.setImageBitmap(scaleBitmap(bmp, 280));
                } else {
                    Bitmap bmp = BitmapFactory.decodeFile(path);
                    if (bmp != null) iv.setImageBitmap(scaleBitmap(bmp, 280));
                    else            iv.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } catch (Exception e) {
                iv.setImageResource(android.R.drawable.ic_menu_gallery);
            }
            return iv;
        }

        private Bitmap scaleBitmap(Bitmap src, int size) {
            int w = src.getWidth(), h = src.getHeight();
            float scale = Math.max((float) size / w, (float) size / h);
            return Bitmap.createScaledBitmap(src, (int)(w*scale), (int)(h*scale), true);
        }
    }
}
