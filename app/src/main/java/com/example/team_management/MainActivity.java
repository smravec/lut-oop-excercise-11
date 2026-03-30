package com.example.team_management;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity {

    // --- 1. Entities & Interfaces ---
    public interface SoccerEntity {
        String getId();
        String getName();
        String getDetails();
    }

    public static class Team implements SoccerEntity {
        String name, country, league, stadium; int founded;
        public Team(String name, String country, String league, String stadium, int founded) {
            this.name = name; this.country = country; this.league = league; this.stadium = stadium; this.founded = founded;
        }
        @Override public String getId() { return name; }
        @Override public String getName() { return name; }
        @Override public String getDetails() { return country + " | " + league + " | " + stadium + " (" + founded + ")"; }
        public String getLeague() { return league; }
    }

    public static class Player implements SoccerEntity {
        String name, country, position, team; int age, number;
        public Player(String name, int age, String country, String position, String team, int number) {
            this.name = name; this.age = age; this.country = country; this.position = position; this.team = team; this.number = number;
        }
        @Override public String getId() { return name; }
        @Override public String getName() { return name; }
        @Override public String getDetails() { return team + " | #" + number + " | " + position + " | Age: " + age; }
        public String getTeam() { return team; }
    }

    public static class Match implements SoccerEntity {
        String homeTeam, awayTeam, score, competition, date, stadium;
        public Match(String homeTeam, String awayTeam, String score, String competition, String date, String stadium) {
            this.homeTeam = homeTeam; this.awayTeam = awayTeam; this.score = score; this.competition = competition; this.date = date; this.stadium = stadium;
        }
        @Override public String getId() { return homeTeam + " vs " + awayTeam; }
        @Override public String getName() { return homeTeam + " vs " + awayTeam; }
        @Override public String getDetails() { return score + " | " + competition + " | " + date; }
        public String getHomeTeam() { return homeTeam; }
        public String getAwayTeam() { return awayTeam; }
    }

    // --- 2. Iterators ---
    public interface CustomIterator<T> {
        boolean hasNext();
        T next();
    }

    public static class TeamIterator implements CustomIterator<Team> {
        private final List<Team> teams;
        private int index = 0;
        public TeamIterator(List<Team> teams) { this.teams = teams; }
        @Override public boolean hasNext() { return index < teams.size(); }
        @Override public Team next() { return teams.get(index++); }
    }

    // --- 3. Repositories (Generics) ---
    public static class Repository<T extends SoccerEntity> {
        protected List<T> items = new ArrayList<>();
        public List<T> getAll() { return items; }
        public void add(T item) { items.add(item); }
        public List<T> filter(Predicate<T> predicate) {
            return items.stream().filter(predicate).collect(Collectors.toList());
        }
    }

    public static class TeamRepository extends Repository<Team> {
        public List<Team> filterByLeague(String league) {
            return filter(t -> t.getLeague().equalsIgnoreCase(league));
        }
    }

    public static class PlayerRepository extends Repository<Player> {
        public List<Player> filterByTeam(String team) {
            return filter(p -> p.getTeam().equalsIgnoreCase(team));
        }
    }

    public static class MatchRepository extends Repository<Match> {
        public List<Match> filterByTeam(String team) {
            return filter(m -> m.getHomeTeam().equalsIgnoreCase(team) || m.getAwayTeam().equalsIgnoreCase(team));
        }
    }

    // --- 4. Data Provider ---
    public static class DataProvider<T extends SoccerEntity> {
        public void loadData(Repository<T> repo, List<T> data) {
            data.forEach(repo::add); // Lambda usage
        }

        public static List<Team> createSampleTeams() {
            List<Team> teams = new ArrayList<>();
            teams.add(new Team("FC Barcelona", "Spain", "La Liga", "Camp Nou", 1899));
            teams.add(new Team("Manchester United", "England", "Premier League", "Old Trafford", 1878));
            teams.add(new Team("Bayern Munich", "Germany", "Bundesliga", "Allianz Arena", 1900));
            teams.add(new Team("Juventus", "Italy", "Serie A", "Allianz Stadium", 1897));
            teams.add(new Team("Paris Saint-Germain", "France", "Ligue 1", "Parc des Princes", 1970));
            return teams;
        }

        public static List<Player> createSamplePlayers() {
            List<Player> players = new ArrayList<>();
            players.add(new Player("Lionel Messi", 34, "Argentina", "Forward", "FC Barcelona", 10));
            players.add(new Player("Cristiano Ronaldo", 36, "Portugal", "Forward", "Juventus", 7));
            players.add(new Player("Robert Lewandowski", 32, "Poland", "Forward", "Bayern Munich", 9));
            players.add(new Player("Kevin De Bruyne", 29, "Belgium", "Midfielder", "Manchester City", 17));
            players.add(new Player("Virgil van Dijk", 30, "Netherlands", "Defender", "Liverpool", 4));
            return players;
        }

        public static List<Match> createSampleMatches() {
            List<Match> matches = new ArrayList<>();
            matches.add(new Match("FC Barcelona", "Real Madrid", "2-1", "La Liga", "2023-04-10", "Camp Nou"));
            matches.add(new Match("Manchester United", "Liverpool", "0-3", "Premier League", "2023-03-15", "Old Trafford"));
            matches.add(new Match("Bayern Munich", "Borussia Dortmund", "4-2", "Bundesliga", "2023-04-01", "Allianz Arena"));
            matches.add(new Match("Juventus", "AC Milan", "1-1", "Serie A", "2023-03-20", "Allianz Stadium"));
            return matches;
        }
    }

    // --- 5. UI & Logic ---
    private final TeamRepository teamRepo = new TeamRepository();
    private final PlayerRepository playerRepo = new PlayerRepository();
    private final MatchRepository matchRepo = new MatchRepository();
    private GenericAdapter adapter;
    private int currentTab = 0;
    private boolean sortAscending = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Load Data
        new DataProvider<Team>().loadData(teamRepo, DataProvider.createSampleTeams());
        new DataProvider<Player>().loadData(playerRepo, DataProvider.createSamplePlayers());
        new DataProvider<Match>().loadData(matchRepo, DataProvider.createSampleMatches());

        // Test Custom Iterator (Prints to console to fulfill requirement)
        TeamIterator iterator = new TeamIterator(teamRepo.getAll());
        while (iterator.hasNext()) { System.out.println("Iterator loaded: " + iterator.next().getName()); }

        // Setup UI
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GenericAdapter(new ArrayList<>(teamRepo.getAll()));
        recyclerView.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                updateList("");
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        EditText searchBox = findViewById(R.id.searchBox);
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        Button sortBtn = findViewById(R.id.sortButton);
        sortBtn.setOnClickListener(v -> {
            sortAscending = !sortAscending;
            updateList(searchBox.getText().toString());
        });
    }

    private void updateList(String query) {
        List<? extends SoccerEntity> currentList;
        if (currentTab == 0) currentList = teamRepo.filter(t -> t.getName().toLowerCase().contains(query.toLowerCase()));
        else if (currentTab == 1) currentList = playerRepo.filter(p -> p.getName().toLowerCase().contains(query.toLowerCase()));
        else currentList = matchRepo.filter(m -> m.getName().toLowerCase().contains(query.toLowerCase()));

        // Sorting using lambdas
        List<SoccerEntity> sortedList = new ArrayList<>(currentList);
        sortedList.sort(sortAscending
                ? Comparator.comparing(SoccerEntity::getName)
                : (e1, e2) -> e2.getName().compareTo(e1.getName()));

        adapter.setData(sortedList);
    }

    // --- 6. Generic Adapter  ---
    private static class GenericAdapter extends RecyclerView.Adapter<GenericAdapter.ViewHolder> {
        private List<SoccerEntity> data;

        public GenericAdapter(List<SoccerEntity> data) { this.data = data; }
        public void setData(List<SoccerEntity> data) { this.data = data; notifyDataSetChanged(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView text;
            ViewHolder(TextView v) { super(v); text = v; }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            tv.setPadding(32, 32, 32, 32);
            tv.setTextSize(16f);
            return new ViewHolder(tv);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SoccerEntity item = data.get(position);
            holder.text.setText(item.getName() + "\n" + item.getDetails());

            // Lambda for click handler
            holder.text.setOnClickListener(v ->
                    Toast.makeText(v.getContext(), "Selected: " + item.getName(), Toast.LENGTH_SHORT).show()
            );
        }

        @Override public int getItemCount() { return data.size(); }
    }
}