import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

interface IFile {
    String getFileName();
    long getFileSize();
    String getFileInfo(int indent);
    void sortBySize();
    long findLargestFile();
}

class File implements IFile {
    String name;
    long size;

    public File(String name, long size) {
        this.name = name;
        this.size = size;
    }

    @Override
    public String getFileName() {
        return name;
    }

    @Override
    public long getFileSize() {
        return size;
    }

    @Override
    public String getFileInfo(int indent) {
        return String.format("%sFile name: %10s File size: %10d%n",
                "    ".repeat(indent), name, size);
    }

    @Override
    public void sortBySize() {
        // one file, nothing to sort
    }

    @Override
    public long findLargestFile() {
        return size;
    }
}

class Folder implements IFile {
    private String name;
    private List<IFile> files = new ArrayList<>();

    public Folder(String name) {
        this.name = name;
    }

    void addFile(IFile file) throws FileNameExistsException {
        boolean nameTaken = files.stream()
                .anyMatch(f -> f.getFileName().equals(file.getFileName()));
        if (nameTaken) {
            throw new FileNameExistsException(String.format(
                    "There is already a file named %s in the folder %s",
                    file.getFileName(), name));
        }
        files.add(file);
    }

    @Override
    public String getFileName() {
        return name;
    }

    @Override
    public long getFileSize() {
        return files.stream().mapToLong(IFile::getFileSize).sum();
    }

    @Override
    public String getFileInfo(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%sFolder name: %10s Folder size: %10d%n",
                "    ".repeat(indent), name, getFileSize()));
        for (IFile f : files) {
            sb.append(f.getFileInfo(indent + 1));     // each child, one level deeper
        }
        return sb.toString();
    }

    @Override
    public void sortBySize() {
        files.sort(Comparator.comparingLong(IFile::getFileSize));   // sorts the list itself
        files.forEach(IFile::sortBySize);                          // then every child
    }

    @Override
    public long findLargestFile() {
        return files.stream()
                .mapToLong(IFile::findLargestFile)
                .max()
                .orElse(0);                                        // empty folder
    }
}

class FileNameExistsException extends Exception {
    public FileNameExistsException(String message) {
        super(message);
    }
}

class FileSystem {
    Folder root = new Folder("root");

    void addFile(IFile file) throws FileNameExistsException {
        root.addFile(file);
    }

    void sortBySize() {
        root.sortBySize();
    }

    long findLargestFile() {
        return root.findLargestFile();
    }

    @Override
    public String toString() {
        return root.getFileInfo(0);
    }
}
public class CompositeAud {
    public static void main(String[] args) {
        try {
            Folder docs = new Folder("docs");
            docs.addFile(new File("cv", 300));
            docs.addFile(new File("notes", 100));

            FileSystem fs = new FileSystem();
            fs.addFile(new File("movie", 900));
            fs.addFile(docs);
            fs.addFile(new File("photo", 200));

            System.out.printf("%s", fs);
            fs.sortBySize();
            System.out.printf("%s", fs);
            System.out.printf("Largest: %d%n", fs.findLargestFile());

            docs.addFile(new File("cv", 50));   // same name twice
        } catch (FileNameExistsException e) {
            System.out.printf("%s%n", e.getMessage());
        }
    }
}
