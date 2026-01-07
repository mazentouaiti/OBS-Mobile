package com.example.mergeall.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mergeall.R;
import com.example.mergeall.models.Video;

import java.util.List;

public class VideoSuggestedAdapter
        extends RecyclerView.Adapter<VideoSuggestedAdapter.Holder> {

    List<Video> list;
    OnClick listener;

    public interface OnClick {
        void click(Video video);
    }

    public VideoSuggestedAdapter(List<Video> list, OnClick l) {
        this.list = list;
        this.listener = l;
    }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView thumb;
        TextView title, meta;

        Holder(View v) {
            super(v);
            thumb = v.findViewById(R.id.imageThumb);
            title = v.findViewById(R.id.textTitle);
            meta = v.findViewById(R.id.textMeta);
        }
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suggested_video, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder h, int i) {
        Video v = list.get(i);

        h.title.setText(v.getTitle());
        h.meta.setText(v.getUploaderName() + " • " + v.getViews() + " views");

        Glide.with(h.thumb.getContext())
                .load(v.getThumbnailUrl())
                .into(h.thumb);

        h.itemView.setOnClickListener(view -> listener.click(v));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
