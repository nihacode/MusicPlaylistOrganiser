import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Music Playlist Organizer with Swing GUI.
 * Demonstrates LinkedList, HashMap, and Queue.
 */
public class MusicPlaylistOrganizerGUI extends JFrame {
    private LinkedList<Song> playlist; // Doubly-linked list for navigation
    private HashMap<String, Song> songMap; // For O(1) lookups by title
    private Queue<Song> nowPlayingQueue; // FIFO for upcoming songs
    private int currentIndex; // For navigation in playlist

    // GUI Components
    private JTextArea playlistArea;
    private JTextArea queueArea;
    private JLabel currentSongLabel;
    private JLabel structureLabel;

    public MusicPlaylistOrganizerGUI() {
        this.playlist = new LinkedList<>();
        this.songMap = new HashMap<>();
        this.nowPlayingQueue = new LinkedList<>();
        this.currentIndex = -1;

        initializeGUI();
        updateViews();
    }

    private void initializeGUI() {
        setTitle("🎧 Music Playlist Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // Center on screen

        // Gradient-like background (using panels)
        getContentPane().setBackground(new Color(75, 0, 130)); // Purple base

        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(75, 0, 130));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: Current Song & Structure
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(new Color(147, 0, 255)); // Purple
        currentSongLabel = new JLabel("No song playing", SwingConstants.CENTER);
        currentSongLabel.setForeground(Color.WHITE);
        currentSongLabel.setFont(new Font("Arial", Font.BOLD, 16));
        structureLabel = new JLabel("Playlist empty", SwingConstants.CENTER);
        structureLabel.setForeground(Color.LIGHT_GRAY);
        structureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        topPanel.add(currentSongLabel);
        topPanel.add(structureLabel);

        // Center: Views (Playlist & Queue)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setBackground(new Color(75, 0, 130));

        playlistArea = new JTextArea(8, 40);
        playlistArea.setEditable(false);
        playlistArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        playlistArea.setBackground(new Color(255, 192, 203)); // Pink tint
        JScrollPane playlistScroll = new JScrollPane(playlistArea);
        playlistScroll.setBorder(BorderFactory.createTitledBorder("Playlist"));

        queueArea = new JTextArea(4, 40);
        queueArea.setEditable(false);
        queueArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        queueArea.setBackground(new Color(173, 216, 230)); // Blue tint
        JScrollPane queueScroll = new JScrollPane(queueArea);
        queueScroll.setBorder(BorderFactory.createTitledBorder("Now Playing Queue (FIFO)"));

        splitPane.setTopComponent(playlistScroll);
        splitPane.setBottomComponent(queueScroll);
        splitPane.setDividerLocation(350);

        // Bottom: Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 3, 5, 5));
        buttonPanel.setBackground(new Color(75, 0, 130));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Button styles
        JButton[] buttons = {
            createButton("Add Song", e -> addSong()),
            createButton("Next Song", e -> nextSong()),
            createButton("Prev Song", e -> prevSong()),
            createButton("Search", e -> searchSong()),
            createButton("Sort", e -> sortPlaylist()),
            createButton("Shuffle", e -> shufflePlaylist()),
            createButton("Enqueue Current", e -> enqueueCurrent()),
            createButton("Dequeue & Play", e -> dequeueAndPlay()),
            createButton("View Queue", e -> viewQueue())
        };

        for (JButton btn : buttons) {
            buttonPanel.add(btn);
        }

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JButton createButton(String text, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(255, 105, 180)); // Pink
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
        btn.addActionListener(listener);
        return btn;
    }

    // Data Structure Methods (same as before, but update GUI)
    static class Song {
        private String title, artist, genre, album;
        private int duration, year;

        public Song(String title, String artist, int duration, String genre, String album, int year) {
            this.title = title;
            this.artist = artist;
            this.duration = duration;
            this.genre = genre;
            this.album = album;
            this.year = year;
        }

        // Getters
        public String getTitle() { return title; }
        public String getArtist() { return artist; }
        public int getDuration() { return duration; }
        public String getGenre() { return genre; }
        public String getAlbum() { return album; }
        public int getYear() { return year; }

        @Override
        public String toString() {
            return String.format("%s by %s (%d:%02d) - %s, %s (%d)",
                    title, artist, duration / 60, duration % 60, genre, album, year);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Song)) return false;
            return title.equals(((Song) obj).title);
        }

        @Override
        public int hashCode() {
            return title.hashCode();
        }
    }

    private void addSong() {
        JTextField titleField = new JTextField();
        JTextField artistField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField genreField = new JTextField();
        JTextField albumField = new JTextField();
        JTextField yearField = new JTextField();

        Object[] fields = {
            "Title:", titleField,
            "Artist:", artistField,
            "Duration (sec):", durationField,
            "Genre:", genreField,
            "Album:", albumField,
            "Year:", yearField
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add Song", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Song song = new Song(titleField.getText(), artistField.getText(),
                        Integer.parseInt(durationField.getText()), genreField.getText(),
                        albumField.getText(), Integer.parseInt(yearField.getText()));
                playlist.add(song);
                songMap.put(song.getTitle(), song);
                JOptionPane.showMessageDialog(this, "Added: " + song);
                updateViews();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number input!");
            }
        }
    }

    private void nextSong() {
        if (playlist.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Playlist empty!");
            return;
        }
        currentIndex = (currentIndex + 1) % playlist.size();
        updateViews();
        JOptionPane.showMessageDialog(this, "Now playing: " + getCurrentSong());
    }

    private void prevSong() {
        if (playlist.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Playlist empty!");
            return;
        }
        currentIndex = (currentIndex - 1 + playlist.size()) % playlist.size();
        updateViews();
        JOptionPane.showMessageDialog(this, "Now playing: " + getCurrentSong());
    }

    private Song getCurrentSong() {
        return playlist.get(currentIndex);
    }

    private String visualizePlaylist() {
        if (playlist.isEmpty()) return "Empty";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < playlist.size(); i++) {
            sb.append(playlist.get(i).getTitle().substring(0, Math.min(10, playlist.get(i).getTitle().length())));
            if (i == currentIndex) sb.append(" *");
            if (i < playlist.size() - 1) sb.append(" <-> ");
        }
        return sb.toString();
    }

    private void searchSong() {
        String query = JOptionPane.showInputDialog(this, "Search by title or artist:");
        if (query != null && !query.isEmpty()) {
            List<Song> results = songMap.values().stream()
                    .filter(s -> s.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            s.getArtist().toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList());
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No songs found.");
            } else {
                StringBuilder msg = new StringBuilder("Results:\n");
                results.forEach(s -> msg.append("- ").append(s).append("\n"));
                JOptionPane.showMessageDialog(this, msg.toString());
            }
        }
    }

    private void sortPlaylist() {
        if (playlist.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Playlist empty!");
            return;
        }
        String[] options = {"title", "artist", "duration"};
        String criteria = (String) JOptionPane.showInputDialog(this, "Sort by:", "Sort", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (criteria != null) {
            switch (criteria) {
                case "title": playlist.sort(Comparator.comparing(Song::getTitle)); break;
                case "artist": playlist.sort(Comparator.comparing(Song::getArtist)); break;
                case "duration": playlist.sort(Comparator.comparingInt(Song::getDuration)); break;
            }
            songMap.clear();
            for (Song song : playlist) songMap.put(song.getTitle(), song);
            updateViews();
            JOptionPane.showMessageDialog(this, "Playlist sorted by " + criteria + "!");
        }
    }

    private void shufflePlaylist() {
        if (playlist.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Playlist empty!");
            return;
        }
        Collections.shuffle(playlist);
        songMap.clear();
        for (Song song : playlist) songMap.put(song.getTitle(), song);
        currentIndex = -1;
        updateViews();
        JOptionPane.showMessageDialog(this, "Playlist shuffled!");
    }

    private void enqueueCurrent() {
        if (currentIndex == -1) {
            JOptionPane.showMessageDialog(this, "No current song. Play one first.");
            return;
        }
        Song song = getCurrentSong();
        nowPlayingQueue.offer(song);
        updateViews();
        JOptionPane.showMessageDialog(this, "Enqueued: " + song);
    }

    private void dequeueAndPlay() {
        Song next = nowPlayingQueue.poll();
        if (next == null) {
            JOptionPane.showMessageDialog(this, "Queue empty!");
        } else {
            JOptionPane.showMessageDialog(this, "Playing from queue: " + next);
            currentIndex = playlist.indexOf(next);
            updateViews();
        }
    }

    private void viewQueue() {
        updateViews(); // Refreshes queue area
        JOptionPane.showMessageDialog(this, queueArea.getText());
    }

    private void updateViews() {
        // Playlist
        playlistArea.setText(playlist.stream().map(Song::toString).collect(Collectors.joining("\n")));
        
        // Queue
        queueArea.setText(nowPlayingQueue.stream().map(Song::toString).collect(Collectors.joining("\n")));
        
        // Current
        if (currentIndex != -1 && !playlist.isEmpty()) {
            currentSongLabel.setText("Now Playing: " + getCurrentSong().toString());
        } else {
            currentSongLabel.setText("No song playing");
        }
        
        // Structure
        structureLabel.setText("Linked Structure: " + visualizePlaylist());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MusicPlaylistOrganizerGUI().setVisible(true);
        });
    }
}