package pro.androidx.activities.about;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.besome.sketch.lib.base.BaseAppCompatActivity;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import mod.hey.studios.util.Helper;
import pro.androidx.R;
import pro.androidx.activities.about.fragments.BetaChangesFragment;
import pro.androidx.activities.about.fragments.ChangeLogFragment;
import pro.androidx.activities.about.fragments.TeamFragment;
import pro.androidx.activities.about.models.AboutAppViewModel;
import pro.androidx.activities.about.models.AboutResponseModel;
import pro.androidx.databinding.ActivityAboutAppBinding;

public class AboutActivity extends BaseAppCompatActivity {

    private static final String ABOUT_DATA_JSON = "{\"discordInviteLink\":\"https://github.com/promikailamin/AndroidX\",\"team\":[{\"user_username\":\"promikailamin\",\"description\":\"Owner & Developer\",\"user_img\":\"https://github.com/promikailamin.png\",\"is_core_team\":true,\"is_active\":true}],\"changelog\":[]}";

    public AboutAppViewModel aboutAppData;
    private ActivityAboutAppBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);

        binding = ActivityAboutAppBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        aboutAppData = new ViewModelProvider(this).get(AboutAppViewModel.class);

        initViews();
        initData();
    }

    private void initViews() {
        binding.toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
        binding.githubButton.setOnClickListener(v -> {
            String githubLink = aboutAppData.getDiscordInviteLink().getValue();
            if (githubLink != null) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(githubLink)));
            }
        });
        AboutAdapter adapter = new AboutAdapter(this);
        binding.viewPager.setOffscreenPageLimit(3);
        binding.viewPager.setAdapter(adapter);

        String[] tabTitles = new String[]{
                Helper.getResString(R.string.about_team_title),
                Helper.getResString(R.string.about_changelog_title),
                Helper.getResString(R.string.about_beta_changes_title)
        };

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> tab.setText(tabTitles[position])).attach();

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == 0) {
                    binding.githubButton.extend();
                } else {
                    binding.githubButton.shrink();
                }
            }
        });

        String toSelect = getIntent().getStringExtra("select");
        if (toSelect != null) {
            if ("changelog".equals(toSelect)) {
                binding.viewPager.setCurrentItem(1);
            } else if ("betaChanges".equals(toSelect)) {
                binding.viewPager.setCurrentItem(2);
            }
        }
    }

    private void initData() {
        try {
            AboutResponseModel aboutResponseModel = new Gson().fromJson(ABOUT_DATA_JSON, AboutResponseModel.class);
            aboutAppData.setDiscordInviteLink(aboutResponseModel.getDiscordInviteLink());
            aboutAppData.setTeamMembers(aboutResponseModel.getTeam());
            aboutAppData.setChangelog(aboutResponseModel.getChangelog());
        } catch (JsonSyntaxException ignored) {
        }
    }

    // ----------------- classes ----------------- //

    public static class AboutAdapter extends FragmentStateAdapter {
        public AboutAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return switch (position) {
                case 1 -> new ChangeLogFragment();
                case 2 -> new BetaChangesFragment();
                default -> new TeamFragment();
            };
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}
