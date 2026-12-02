import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

class PostNotFoundException extends Exception {
    private String id;

    public PostNotFoundException(String id) {
        super("Post " + id + " not found");
    }
}

class Post {
    private String id;
    private String author;
    private String text;
    private Set<Comment> comments = new TreeSet<>(Comparator.comparing(Comment::getTimestamp).thenComparing(Comment::getId));
    private Set<String> likes = new HashSet<>();

    public Post(String id, String author, String text) {
        this.id = id;
        this.author = author;
        this.text = text;
    }

    public String getId() {
        return id;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Set<String> getHashtags() {
        Set<String> hashtags = new TreeSet<>();
        String[] parts = text.split("\\s+");
        for (String part : parts) {
            if (part.startsWith("#") && part.length() != 1) {
                hashtags.add(part.substring(1).toLowerCase());
            }
        }
        return hashtags;
    }

    @Override
    public String toString() {
        // TODO: ID @author: text
        return String.format("%s @%s: %s", id, author, text);
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }

    public List<Comment> getComments() {
        return new ArrayList<>(comments);
    }

    public int getCommentCount() {
        return comments.size();
    }

    public boolean addLike(String user) {
        likes.add(user);
    }

    public int getLikes() {
        return likes.size();
    }
}

class Feed {
    private Map<String, Post> posts = new TreeMap<>();

    public boolean addPost(Post post) {
        if (!posts.containsKey(post.getId())) {
            posts.put(post.getId(), post);
            return true;
        }
        return false;
    }

    public Post findById(String id) {
        if (!posts.containsKey(id)) {
            return null;
        }
        return posts.get(id);
    }

    public boolean removePost(String id) {
        if (!posts.containsKey(id)) {
            return false;
        }
        posts.remove(id);
        return true;
    }

    public int size() {
        return posts.size();
    }

    public Set<String> getAuthors() {
        return posts.values().stream().map(Post::getAuthor).collect(Collectors.toCollection(TreeSet::new));
    }

    public Set<String> postsBy(String author) {
        return posts.values().stream().filter(p -> p.getAuthor().equals(author)).map(Post::getId).collect(Collectors.toCollection(TreeSet::new));
    }

    public Map<String, Integer> tagCounts() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Post p : posts.values()) {
            for (String hashtag : p.getHashtags()) {
                counts.merge(hashtag, 1, Integer::sum);
            }
        }
        return counts;
    }

    public Set<String> postsWithTag(String tag) {
        Set<String> postIds = new TreeSet<>();
        for (Post p : posts.values()) {
            for (String hashtag : p.getHashtags()) {
                if (hashtag.equalsIgnoreCase(tag)) {
                    postIds.add(p.getId());
                }
            }
        }
        return postIds;
    }

    public void comment(String postId, String commentId, String author, String text, long timestamp) throws PostNotFoundException {
        if (!posts.containsKey(postId)) {
            throw new PostNotFoundException("post not found");
        }
        Post post = posts.get(postId);
        post.addComment(new Comment(commentId, author, text, timestamp));
    }

    public boolean like(String postId, String user) throws PostNotFoundException {
        if (!posts.containsKey(postId)) {
            throw new PostNotFoundException("post not found");
        }
        Post post = posts.get(postId);
        return post.addLike(user);
    }

    public void printThread(OutputStream os, String postId) throws PostNotFoundException {
        PrintWriter pw = new PrintWriter(os);
        if (!posts.containsKey(postId)) {
            throw new PostNotFoundException("post not found");
        }
        Post post = posts.get(postId);
        pw.println(post);
        for (Comment comment : post.getComments()) {
            pw.println(comment);
        }
        pw.flush();
    }

    public Map<String, Integer> activityPerUser() {
        Map<String, Integer> result = new TreeMap<>();
        for (Post p : posts.values()) {
            result.merge(p.getAuthor(), 1, Integer::sum);
            for (Comment comment : p.getComments()) {
                result.merge(comment.getAuthor(), 1, Integer::sum);
            }
        }
        return result;
    }

    public Optional<Post> mostLikedPost() {
        return posts.values().stream()
                .max(Comparator.comparing(Post::getLikes)
                        .thenComparing(Post::getId, Comparator.reverseOrder()));
    }

    public String mostCommentedPostId(String author) {
        return posts.values().stream().filter(p -> p.getAuthor().equals(author))
                .max(Comparator.comparing(Post::getCommentCount)
                        .thenComparing(Post::getId, Comparator.reverseOrder()))
                .map(Post::getId).orElse(null);
    }

    public Map<String, String> mostDiscussedPostPerAuthor() {
        Map<String, String> result = new TreeMap<>();
        for (String author : getAuthors()) {
            result.put(author, mostCommentedPostId(author));
        }
        return result;
    }

    public void printUserReport(OutputStream os, String user) {
        PrintWriter pw = new PrintWriter(os);
        List<Post> userPosts = posts.values().stream()
                .filter(p -> p.getAuthor().equals(user))
                .sorted(Comparator.comparing(Post::getCommentCount, Comparator.reverseOrder())
                        .thenComparing(Post::getLikes, Comparator.reverseOrder())
                        .thenComparing(Post::getId))
                .collect(Collectors.toList());

        if (userPosts.isEmpty()) {
            pw.println("No posts");
            pw.flush();
            return;
        }

        for (Post p : userPosts) {
            pw.printf("%s comments: %d likes: %d%n", p.getId(), p.getCommentCount(), p.getLikes());
        }
        pw.printf("Total: %d posts, %d comments, %d likes%n",
                userPosts.size(),
                userPosts.stream().mapToInt(Post::getCommentCount).sum(),
                userPosts.stream().mapToInt(Post::getLikes).sum());
        pw.flush();
    }

    public Set<String> commentersOf(String author) {
        return posts.values().stream()
                .filter(p -> p.getAuthor().equals(author))
                .flatMap(p -> p.getComments().stream())
                .map(Comment::getAuthor)
                .filter(a -> !a.equals(author))
                .collect(Collectors.toCollection(TreeSet::new));
    }
}

class Comment {
    private String id;
    private String author;
    private String text;
    private long timestamp;

    public Comment(String id, String author, String text, long timestamp) {
        this.id = id;
        this.author = author;
        this.text = text;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s: %s", timestamp, author, text);
    }
}