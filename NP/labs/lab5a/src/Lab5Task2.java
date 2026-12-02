import java.util.*;
import java.util.stream.Collectors;

class Post {
    private String id;
    private String author;
    private String text;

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
            if (part.startsWith("#") && part.length()!=1) {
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
}

class Feed {
    Map<String, Post> posts = new TreeMap<>();

    public boolean addPost(Post post) {
        if (!posts.containsKey(post.getId())){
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
        return counts;    }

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
}