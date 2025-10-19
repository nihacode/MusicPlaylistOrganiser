#include <stdio.h>
#include <stdlib.h>
#include <string.h>

// --- Definitions and Constants ---
#define MAX_TITLE_LEN 100
#define MAX_ARTIST_LEN 50
#define HASH_TABLE_SIZE 10 // Size for the simple Hash Map

// --- 1. Linked List & Hash Map Structure (Metadata Store) ---

/**
 * Node structure for the Doubly Linked List (Playlist)
 * and the storage for the Hash Map.
 */
typedef struct SongNode {
    // Song Metadata
    int id; // Unique ID for hash key access
    char title[MAX_TITLE_LEN];
    char artist[MAX_ARTIST_LEN];
    int duration_seconds;

    // Doubly Linked List Pointers (Playlist Traversal)
    struct SongNode* prev;
    struct SongNode* next;

    // Singly Linked List Pointer (Hash Map Buckets)
    struct SongNode* hash_next;
} SongNode;

/**
 * Structure to represent the main Playlist (Doubly Linked List).
 */
typedef struct Playlist {
    SongNode* head;
    SongNode* tail;
    SongNode* current_song;
    int song_count;
} Playlist;

/**
 * Structure to represent the Hash Table (Metadata Store).
 * This allows O(1) average time lookup of a song by its ID.
 */
typedef struct HashTable {
    SongNode* buckets[HASH_TABLE_SIZE];
} HashTable;

// --- 2. Queue Structure (Play Next Queue) ---

/**
 * Node structure for the Singly Linked List (Play Next Queue).
 */
typedef struct QueueNode {
    SongNode* song_data; // Pointer to the actual SongNode in the Playlist
    struct QueueNode* next;
} QueueNode;

/**
 * Structure to represent the Play Next Queue.
 */
typedef struct SongQueue {
    QueueNode* front; // Head of the queue
    QueueNode* rear;  // Tail of the queue
} SongQueue;

// --- Global Data Structures ---
Playlist main_playlist = {NULL, NULL, NULL, 0};
HashTable metadata_store = {{NULL}};
SongQueue play_next_queue = {NULL, NULL};


// --- Hash Function ---
/**
 * Simple hash function based on the song's ID.
 * @param id The unique ID of the song.
 * @return The bucket index.
 */
int hash_function(int id) {
    return id % HASH_TABLE_SIZE;
}

// --- Hash Map Functions (Metadata) ---

/**
 * Inserts a SongNode pointer into the Hash Map.
 * @param node The SongNode to insert.
 */
void hash_insert(SongNode* node) {
    int index = hash_function(node->id);
    node->hash_next = metadata_store.buckets[index];
    metadata_store.buckets[index] = node;
}

/**
 * Searches for a song in the Hash Map by ID.
 * @param id The ID to search for.
 * @return The found SongNode, or NULL if not found.
 */
SongNode* hash_search_by_id(int id) {
    int index = hash_function(id);
    SongNode* current = metadata_store.buckets[index];
    while (current != NULL) {
        if (current->id == id) {
            return current;
        }
        current = current->hash_next;
    }
    return NULL;
}

// --- Queue Functions (Play Next) ---

/**
 * Enqueues a song to the Play Next Queue.
 * @param song The SongNode data to enqueue.
 */
void enqueue_song(SongNode* song) {
    QueueNode* new_node = (QueueNode*)malloc(sizeof(QueueNode));
    if (new_node == NULL) {
        perror("Failed to allocate memory for queue node");
        return;
    }
    new_node->song_data = song;
    new_node->next = NULL;

    if (play_next_queue.rear == NULL) {
        play_next_queue.front = play_next_queue.rear = new_node;
    } else {
        play_next_queue.rear->next = new_node;
        play_next_queue.rear = new_node;
    }
    printf("   [QUEUE] Song '%s' added to 'Play Next' queue.\n", song->title);
}

/**
 * Dequeues a song from the Play Next Queue.
 * @return The dequeued SongNode, or NULL if the queue is empty.
 */
SongNode* dequeue_song() {
    if (play_next_queue.front == NULL) {
        return NULL; // Queue is empty
    }

    QueueNode* temp = play_next_queue.front;
    SongNode* song = temp->song_data;

    play_next_queue.front = play_next_queue.front->next;

    if (play_next_queue.front == NULL) {
        play_next_queue.rear = NULL;
    }

    free(temp);
    return song;
}

// --- Playlist (Doubly Linked List) Functions ---

/**
 * Plays the specified song. If a queue exists, it plays from the queue first.
 * @param song The song to play (if queue is empty).
 */
void play_song(SongNode* song) {
    SongNode* next_queued = dequeue_song();

    if (next_queued != NULL) {
        printf("\n=> NOW PLAYING (FROM QUEUE): %s by %s [%d:%02d]\n",
               next_queued->title, next_queued->artist,
               next_queued->duration_seconds / 60, next_queued->duration_seconds % 60);
        // Note: The main playlist pointer remains on the current song
        // to maintain traversal continuity after the queued song finishes.
    } else if (song != NULL) {
        printf("\n=> NOW PLAYING: %s by %s [%d:%02d]\n",
               song->title, song->artist,
               song->duration_seconds / 60, song->duration_seconds % 60);
        main_playlist.current_song = song; // Update the current song pointer
    } else {
        printf("\n[ERROR] Playlist is empty. Cannot play.\n");
    }
}

/**
 * Adds a new song to the end of the playlist.
 */
void add_song() {
    SongNode* new_node = (SongNode*)malloc(sizeof(SongNode));
    if (new_node == NULL) {
        perror("Failed to allocate memory for new song");
        return;
    }

    printf("\n--- Add New Song ---\n");
    printf("Enter Title: ");
    fgets(new_node->title, MAX_TITLE_LEN, stdin);
    new_node->title[strcspn(new_node->title, "\n")] = 0; // Remove newline

    printf("Enter Artist: ");
    fgets(new_node->artist, MAX_ARTIST_LEN, stdin);
    new_node->artist[strcspn(new_node->artist, "\n")] = 0; // Remove newline

    printf("Enter Duration (seconds): ");
    scanf("%d", &new_node->duration_seconds);
    while (getchar() != '\n'); // Consume remaining newline

    // Assign a unique ID and insert into Hash Map
    new_node->id = ++main_playlist.song_count;
    hash_insert(new_node);

    // Doubly Linked List logic (Playlist)
    new_node->next = NULL;
    if (main_playlist.head == NULL) {
        new_node->prev = NULL;
        main_playlist.head = new_node;
        main_playlist.tail = new_node;
        main_playlist.current_song = new_node;
    } else {
        new_node->prev = main_playlist.tail;
        main_playlist.tail->next = new_node;
        main_playlist.tail = new_node;
    }

    printf("\n[SUCCESS] Song '%s' added to playlist with ID: %d.\n", new_node->title, new_node->id);
    play_song(new_node); // Auto-play the newly added song
}

/**
 * Moves the current song pointer to the next song and plays it.
 */
void play_next() {
    if (main_playlist.current_song == NULL) {
        printf("[INFO] Playlist is empty. Cannot play next.\n");
        return;
    }

    // Prioritize playing from the queue
    SongNode* next_queued = dequeue_song();
    if (next_queued != NULL) {
        play_song(next_queued);
        return;
    }

    if (main_playlist.current_song->next != NULL) {
        main_playlist.current_song = main_playlist.current_song->next;
    } else {
        // Wrap around to the head for continuous playback
        main_playlist.current_song = main_playlist.head;
    }

    printf("\n--- Navigating ---\n");
    play_song(main_playlist.current_song);
}

/**
 * Moves the current song pointer to the previous song and plays it.
 */
void play_previous() {
    if (main_playlist.current_song == NULL) {
        printf("[INFO] Playlist is empty. Cannot play previous.\n");
        return;
    }

    if (main_playlist.current_song->prev != NULL) {
        main_playlist.current_song = main_playlist.current_song->prev;
    } else {
        // Wrap around to the tail for continuous playback
        main_playlist.current_song = main_playlist.tail;
    }

    printf("\n--- Navigating ---\n");
    play_song(main_playlist.current_song);
}

/**
 * Displays the entire playlist.
 */
void view_playlist() {
    if (main_playlist.head == NULL) {
        printf("\n[INFO] The playlist is currently empty.\n");
        return;
    }

    SongNode* current = main_playlist.head;
    printf("\n--- Current Playlist (%d Songs) ---\n", main_playlist.song_count);
    int index = 1;
    while (current != NULL) {
        char status = (current == main_playlist.current_song) ? '*' : ' ';
        printf("%c %d. ID %d: %s - %s [%d:%02d]\n",
               status, index++, current->id, current->title, current->artist,
               current->duration_seconds / 60, current->duration_seconds % 60);
        current = current->next;
    }
    printf("------------------------------------\n");
}

/**
 * Prompts user to search for a song by ID using the Hash Map.
 */
void search_by_id() {
    int id;
    printf("Enter Song ID to search: ");
    scanf("%d", &id);
    while (getchar() != '\n'); // Consume remaining newline

    // Search uses the Hash Map (O(1) average time complexity)
    SongNode* found_song = hash_search_by_id(id);

    if (found_song != NULL) {
        printf("\n--- Search Result (ID: %d) ---\n", id);
        printf("Title: %s\n", found_song->title);
        printf("Artist: %s\n", found_song->artist);
        printf("Duration: %d:%02d\n", found_song->duration_seconds / 60, found_song->duration_seconds % 60);
        printf("-----------------------------\n");
    } else {
        printf("\n[INFO] Song with ID %d not found in metadata store.\n", id);
    }
}

/**
 * Prompts user for a song ID to add to the 'Play Next' queue.
 */
void add_to_play_next() {
    int id;
    printf("Enter Song ID to queue next: ");
    scanf("%d", &id);
    while (getchar() != '\n');

    // Find the song using the Hash Map
    SongNode* song = hash_search_by_id(id);

    if (song != NULL) {
        enqueue_song(song);
    } else {
        printf("[ERROR] Song with ID %d not found. Cannot queue.\n", id);
    }
}

// --- Main Program ---
int main() {
    int choice;

    // Add an initial song to get started
    SongNode* initial_song = (SongNode*)malloc(sizeof(SongNode));
    strcpy(initial_song->title, "Panwadi");
    strcpy(initial_song->artist, "A.P.S");
    initial_song->duration_seconds = 221;
    initial_song->id = 1;
    initial_song->prev = NULL;
    initial_song->next = NULL;
    main_playlist.head = main_playlist.tail = main_playlist.current_song = initial_song;
    main_playlist.song_count = 1;
    hash_insert(initial_song);
    printf("Welcome to the NotAMinor!\n");
    play_song(initial_song);

    // Main Menu Loop
    do {
        printf("\n\n--- NotAMinor Menu ---\n");
        printf("1. Add Song\n");
        printf("2. Play Next\n");
        printf("3. Play Previous\n");
        printf("4. View Playlist\n");
        printf("5. Search Song (by ID via Hash Map)\n");
        printf("6. Add to 'Play Next' Queue\n");
        printf("7. Exit\n");
        printf("Enter choice: ");

        // Exception Handling for input
        if (scanf("%d", &choice) != 1) {
            printf("[ERROR] Invalid input. Please enter a number.\n");
            choice = 0; // Set to invalid choice
        }
        while (getchar() != '\n'); // Consume the rest of the line

        switch (choice) {
            case 1:
                add_song();
                break;
            case 2:
                play_next();
                break;
            case 3:
                play_previous();
                break;
            case 4:
                view_playlist();
                break;
            case 5:
                search_by_id();
                break;
            case 6:
                add_to_play_next();
                break;
            case 7:
                printf("\nExiting Music Player. Goodbye!\n");
                // Note: Proper cleanup/freeing memory should be implemented here for full memory management.
                break;
            default:
                printf("[ERROR] Invalid choice. Please try again.\n");
        }
    } while (choice != 7);

    return 0;
}
