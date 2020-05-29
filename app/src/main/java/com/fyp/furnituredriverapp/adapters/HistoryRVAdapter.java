package com.fyp.furnituredriverapp.adapters;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.activities.HistoryDetailActivity;
import com.fyp.furnituredriverapp.classess.FetchURL;
import com.fyp.furnituredriverapp.interfaces.TaskLoadedCallback;
import com.fyp.furnituredriverapp.models.HistoryModel;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class HistoryRVAdapter extends RecyclerView.Adapter<HistoryRVAdapter.Item_History> {

    private Activity activity;
    private List<HistoryModel> historyModelList;

    public HistoryRVAdapter(Activity activity, List<HistoryModel> historyModelList) {
        this.activity = activity;
        this.historyModelList = historyModelList;
    }

    @NonNull
    @Override
    public Item_History onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.item_history, parent,false);
        return new Item_History(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final Item_History holder, int position) {
        final HistoryModel item = historyModelList.get(position);
        if (item != null) {
            holder.dateTimeTV.setText(item.getRequestDateTime());
            holder.cargoTypeNameTV.setText(item.getCargoTypeModel().getCargoName());
            holder.totalFareTV.setText("Rs. " + item.getTotalFare());
            holder.ratingRB.setRating(item.getRating());
            holder.historyModel = item;
            holder.viewDetailFAB.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(activity, HistoryDetailActivity.class);
                    intent.putExtra("historyModel", item);
                    activity.startActivity(intent);
                }
            });
            holder.bindView(position);
        }
    }

    @Override
    public int getItemCount() {
        return historyModelList.size();
    }

    public class Item_History extends RecyclerView.ViewHolder implements OnMapReadyCallback, TaskLoadedCallback {
        private AppCompatTextView cargoTypeNameTV, totalFareTV, dateTimeTV;
        private MapView rideMV;
        private GoogleMap map;
        private Polyline currentPolyline;
        private AppCompatRatingBar ratingRB;
        public HistoryModel historyModel;
        public FloatingActionButton viewDetailFAB;
        private Item_History context;

        public Item_History(@NonNull View itemView) {
            super(itemView);
            context = this;
            cargoTypeNameTV = itemView.findViewById(R.id.item_cargoTypeNameTV);
            totalFareTV = itemView.findViewById(R.id.item_totalFareTV);
            dateTimeTV = itemView.findViewById(R.id.item_dateTimeTV);
            ratingRB = itemView.findViewById(R.id.item_ratingRB);
            viewDetailFAB = itemView.findViewById(R.id.item_viewDetailFAB);
            rideMV = itemView.findViewById(R.id.rideMV);
            if (rideMV != null) {
                // Initialise the MapView
                rideMV.onCreate(null);
                // Set the map ready callback to receive the GoogleMap object
                rideMV.getMapAsync(context);
            }
        }

        @Override
        public void onMapReady(GoogleMap googleMap) {
            MapsInitializer.initialize(activity.getApplicationContext());
            map = googleMap;
            setMapLocation();
        }

        private void setMapLocation() {
            if (map == null)
                return;

            HistoryModel item = (HistoryModel) rideMV.getTag();
            if (item == null)
                return;

            map.setMyLocationEnabled(false);
            map.getUiSettings().setAllGesturesEnabled(false);
            map.setOnMapClickListener(null);
            map.getUiSettings().setMapToolbarEnabled(false);
            map.getUiSettings().setZoomControlsEnabled(false);
            map.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                @Override
                public boolean onMarkerClick(Marker marker) {
                    return true;
                }
            });

            LatLng pickUpLatLng = new LatLng(item.getPickUpLocation().getLatitude(), item.getPickUpLocation().getLongitude());
            LatLng dropOffLatLng = new LatLng(item.getDropOffLocation().getLatitude(), item.getDropOffLocation().getLongitude());
            LatLngBounds.Builder builder = new LatLngBounds.Builder();
            MarkerOptions pickUpOptions = new MarkerOptions()
                    .position(pickUpLatLng)
                    .draggable(false)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
            Marker pickUpMarker = map.addMarker(pickUpOptions);
            builder.include(pickUpMarker.getPosition());

            MarkerOptions dropOffOptions = new MarkerOptions()
                    .position(dropOffLatLng)
                    .draggable(false)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            Marker dropOffMarker = map.addMarker(dropOffOptions);
            builder.include(dropOffMarker.getPosition());

            LatLngBounds bounds = builder.build();

            int width = rideMV.getWidth();
            Double temp = rideMV.getHeight() / 1.5;
            int height = temp.intValue();
            int padding = (int) (width * 0.10); // offset from edges of the map 10% of screen

            CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

            map.moveCamera(cu);

            new FetchURL(context).execute(getUrl(pickUpLatLng, dropOffLatLng, "driving"), "driving");
        }

        private String getUrl(LatLng origin, LatLng dest, String directionMode) {
            // https://maps.googleapis.com/maps/api/directions/json?origin=24.928723,67.040282&destination=24.946630,67.053458&mode=driving&key=AIzaSyDB2Pj5abCnCtwoMAxvHmdCJC_40suXT64
            // Origin of route
            String str_origin = "origin=" + origin.latitude + "," + origin.longitude;
            // Destination of route
            String str_dest = "destination=" + dest.latitude + "," + dest.longitude;
            // Mode
            String mode = "mode=" + directionMode;
            // Building the parameters to the web service
            String parameters = str_origin + "&" + str_dest + "&" + mode;
            // Output format
            String output = "json";
            // Building the url to the web service
            String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters + "&key=" + activity.getString(R.string.google_maps_key);
            return url;
        }

        @Override
        public void onTaskDone(Object... values) {
            if (currentPolyline != null)
                currentPolyline.remove();
            currentPolyline = map.addPolyline((PolylineOptions) values[0]);
        }

        private void bindView(int pos) {
            HistoryModel item = historyModelList.get(pos);
            rideMV.setTag(item);
            setMapLocation();
        }
    }
}
