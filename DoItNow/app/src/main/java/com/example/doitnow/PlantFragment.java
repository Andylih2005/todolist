package com.example.doitnow;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class PlantFragment extends Fragment {
    private ImageView plantImageView;
    @Nullable
    @Override

    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_plant, container, false);

        plantImageView = view.findViewById(R.id.plantImageView);

        updatePlantImage();

        return view;
    }

    private void updatePlantImage() {
        int imageRes = PlantManager.getImageRes();
        plantImageView.setImageResource(imageRes);
    }
}
