package com.fyp.furnituredriverapp.models;

import androidx.fragment.app.Fragment;

public class FragmentModel {
    public Fragment fragment;
    public String fragmentName;

    public FragmentModel(Fragment fragment, String fragmentName) {
        this.fragment = fragment;
        this.fragmentName = fragmentName;
    }

    public Fragment getFragment() {
        return fragment;
    }

    public String getFragmentName() {
        return fragmentName;
    }
}
