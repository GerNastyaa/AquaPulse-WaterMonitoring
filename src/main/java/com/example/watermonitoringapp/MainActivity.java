package com.example.watermonitoringapp;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.TileOverlay;
import com.google.android.gms.maps.model.TileOverlayOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.maps.android.heatmaps.Gradient;
import com.google.maps.android.heatmaps.HeatmapTileProvider;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private TextView riverName, riverStatus, detailsView;
    private String currentYear = "2025";
    private TileOverlay mOverlay;

    private final LatLng VINNYTSIA_CENTER = new LatLng(49.2331, 28.4682);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        View bottomSheet = findViewById(R.id.bottomSheet);
        if (bottomSheet != null) {
            bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

            riverName = findViewById(R.id.riverName);
            riverStatus = findViewById(R.id.riverStatus);
            detailsView = findViewById(R.id.riverDetails);
        }

        ImageView menuIcon = findViewById(R.id.menuIcon);
        if (menuIcon != null) {
            menuIcon.setOnClickListener(v -> showFullScreenMenu());
        }
    }

    private void showFullScreenMenu() {
        final Dialog menuDialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        menuDialog.setContentView(R.layout.menu_full_screen);

        if (menuDialog.getWindow() != null) {
            menuDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        ImageView btnClose = menuDialog.findViewById(R.id.btnCloseMenu);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> menuDialog.dismiss());
        }

        ListView yearListView = menuDialog.findViewById(R.id.yearListView);
        String[] years = {"2022", "2023", "2024", "2025"};

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, years) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text = view.findViewById(android.R.id.text1);
                text.setTextColor(android.graphics.Color.parseColor("#0C4A4A"));
                text.setTextSize(22);
                text.setPadding(20, 40, 20, 40);
                return view;
            }
        };

        if (yearListView != null) {
            yearListView.setAdapter(adapter);
            yearListView.setOnItemClickListener((parent, view, position, id) -> {
                currentYear = years[position];
                updateMapForYear(currentYear);
                menuDialog.dismiss();
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
                Toast.makeText(MainActivity.this, "Обрано період: " + currentYear, Toast.LENGTH_SHORT).show();
            });
        }
        menuDialog.show();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.setPadding(0, 250, 0, 0);

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(VINNYTSIA_CENTER, 13));
        setupMonitoringStations();

        mMap.setOnMarkerClickListener(marker -> {
            riverName.setText(marker.getTitle());
            riverStatus.setText(marker.getSnippet());

            StationData data = (StationData) marker.getTag();
            if (data != null && detailsView != null) {
                String compareText = "";
                if (currentYear.equals("2024")) {
                    compareText = "\n\n⚠️ У 2022 році кисень був вищим на 45%";
                }

                detailsView.setText("Рівень кисню: " + data.oxygen + "\n" +
                        "Температура: " + data.temperature + "\n" +
                        "Забруднення: " + data.pollution + compareText);
            }

            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            return true;
        });

        mMap.setOnMapClickListener(latLng -> bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN));
    }

    private void updateMapForYear(String year) {
        if (mMap == null) return;
        mMap.clear();

        switch (year) {
            case "2022":
                addStation(new LatLng(49.2315, 28.4842), "Пд. Буг (Набережна)", "Статус: Чисто",
                        BitmapDescriptorFactory.HUE_GREEN, new StationData("9.5 мг/л", "14°C", "Дуже низьке"));
                addStation(new LatLng(49.2135, 28.4550), "Пд. Буг (Сабарів)", "Статус: Чисто",
                        BitmapDescriptorFactory.HUE_GREEN, new StationData("9.2 мг/л", "15°C", "Низьке"));
                break;

            case "2024":
                LatLng spot1 = new LatLng(49.2315, 28.4842);
                LatLng spot2 = new LatLng(49.248779, 28.467118);

                addStation(spot1, "Пд. Буг (Набережна)", "Статус: Критично",
                        BitmapDescriptorFactory.HUE_RED, new StationData("3.1 мг/л", "24°C", "Критичне"));
                addStation(spot2, "Пд. Буг (Пляж Хімік)", "Статус: Забруднено",
                        BitmapDescriptorFactory.HUE_ORANGE, new StationData("5.4 мг/л", "22°C", "Високе"));

                // Формуємо точки Heatmap
                List<LatLng> pollutionPoints = new ArrayList<>();
                pollutionPoints.add(new LatLng(49.248779, 28.467118));
                pollutionPoints.add(new LatLng(49.2490, 28.4680));
                pollutionPoints.add(new LatLng(49.2315, 28.4842));
                addHeatMap(pollutionPoints);
                break;

            default:
                setupMonitoringStations();
                break;
        }
    }

    private void setupMonitoringStations() {
        if (mMap != null) {
            addStation(new LatLng(49.2315, 28.4842), "Пд. Буг (Набережна Рошен)", "Статус: Норма",
                    BitmapDescriptorFactory.HUE_GREEN, new StationData("8.2 мг/л", "18°C", "Низьке"));

            addStation(new LatLng(49.248779, 28.467118), "Пд. Буг (Пляж Хімік)", "Статус: Забруднено",
                    BitmapDescriptorFactory.HUE_RED, new StationData("4.5 мг/л", "20°C", "Середнє"));

            addStation(new LatLng(49.2270, 28.4730), "Пд. Буг (Центральний міст)", "Статус: Увага",
                    BitmapDescriptorFactory.HUE_YELLOW, new StationData("6.8 мг/л", "19°C", "Помірне"));

            addStation(new LatLng(49.2135, 28.4550), "Пд. Буг (Сабарівська ГЕС)", "Статус: Норма",
                    BitmapDescriptorFactory.HUE_GREEN, new StationData("7.9 мг/л", "18°C", "Низьке"));
        }
    }

    private void addStation(LatLng point, String title, String status, float color, StationData data) {
        MarkerOptions options = new MarkerOptions()
                .position(point)
                .title(title)
                .snippet(status)
                .icon(BitmapDescriptorFactory.defaultMarker(color));

        Marker marker = mMap.addMarker(options);
        if (marker != null) {
            marker.setTag(data);
        }
    }

    private void addHeatMap(List<LatLng> locations) {
        if (locations.isEmpty()) return;
        try {
            int[] colors = { android.graphics.Color.GREEN, android.graphics.Color.RED };
            float[] startPoints = { 0.2f, 1.0f };
            Gradient gradient = new Gradient(colors, startPoints);

            HeatmapTileProvider provider = new HeatmapTileProvider.Builder()
                    .data(locations)
                    .radius(50)
                    .opacity(0.7)
                    .gradient(gradient)
                    .build();

            if (mOverlay != null) {
                mOverlay.remove();
            }
            mOverlay = mMap.addTileOverlay(new TileOverlayOptions().tileProvider(provider));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class StationData {
        String oxygen; String temperature; String pollution;
        StationData(String oxygen, String temperature, String pollution) {
            this.oxygen = oxygen; this.temperature = temperature; this.pollution = pollution;
        }
    }
}