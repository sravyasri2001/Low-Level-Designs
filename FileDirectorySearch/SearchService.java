import java.util.Arrays;
import java.util.List;

class FileEntity {
    private String name;
    private long size;

    public FileEntity(String name, long size) {
        this.name = name;
        this.size = size;
    }

    public String getName() { return name; }
    public long getSize() { return size; }

    @Override
    public String toString() {
        return "FileEntity{name='" + name + "', size=" + size + "}";
    }
}
public interface FileFilter {
    boolean apply(FileEntity file);
}
public class NameFilter implements FileFilter {

    private String substring;

    public NameFilter(String substring) {
        this.substring = substring;
    }

    @Override
    public boolean apply(FileEntity file) {
        return file.getName().contains(substring);
    }
}
public class SizeFilter implements FileFilter {

    private long minSize;

    public SizeFilter(long minSize) {
        this.minSize = minSize;
    }

    @Override
    public boolean apply(FileEntity file) {
        return file.getSize() >= minSize;
    }
}

public class AndFilter implements FileFilter {

    private List<FileFilter> filters;

    public AndFilter(List<FileFilter> filters) {
        this.filters = filters;
    }

    @Override
    public boolean apply(FileEntity file) {
        for (FileFilter filter : filters) {
            if (!filter.apply(file)) {
                return false;
            }
        }
        return true;
    }
}

public class OrFilter implements FileFilter {

    private List<FileFilter> filters;

    public OrFilter(List<FileFilter> filters) {
        this.filters = filters;
    }

    @Override
    public boolean apply(FileEntity file) {
        for (FileFilter filter : filters) {
            if (filter.apply(file)) {
                return true;
            }
        }
        return false;
    }
}

public class FileSearchService {

    public List<FileEntity> search(List<FileEntity> files, FileFilter filter) {
        List<FileEntity> result = new ArrayList<>();

        for (FileEntity file : files) {
            if (filter.apply(file)) {
                result.add(file);
            }
        }
        return result;
    }
}


public class SearchService {

    public static void main(String[] args) {

        List<FileEntity> files = Arrays.asList(
                new FileEntity("report-january.pdf", 1200),
                new FileEntity("report-february.pdf", 800),
                new FileEntity("notes.txt", 300),
                new FileEntity("presentation.ppt", 5000),
                new FileEntity("logfile.log", 1500)
        );

        // Create filters
        FileFilter nameFilter = new NameFilter("report");
        FileFilter sizeFilter = new SizeFilter(1000);

        // Combine filters using AND
        FileFilter combinedFilter = new AndFilter(Arrays.asList(nameFilter, sizeFilter));

        FileSearchService searchService = new FileSearchService();
        List<FileEntity> result = searchService.search(files, combinedFilter);

        System.out.println("Filtered Files:");
        for (FileEntity f : result) {
            System.out.println(f);
        }
    }
}

