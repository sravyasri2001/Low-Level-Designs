import java.util.*;

class Node {
    int key;
    int value;
    Node prev;
    Node next;

    Node(int key, int value) {
        this.key = key;
        this.value = value;
    }
}

class DoublyLinkedList {
    Node head;
    Node tail;

    DoublyLinkedList() {
        head = new Node(-1, -1);
        tail = new Node(-1, -1);

        head.next = tail;
        tail.prev = head;

        head.prev = null;
        tail.next = null;
    }

    // Insert right after head
    void addNode(Node node) {
        node.next = head.next;
        head.next.prev = node;

        head.next = node;
        node.prev = head;
    }

    void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    // Remove from end (before tail)
    Node removeLastNode() {
        if (tail.prev == head) return null; // empty
        Node last = tail.prev;
        removeNode(last);
        return last;
    }

    void moveToHead(Node node) {
        removeNode(node);
        addNode(node);
    }
}

public class LRUCache {

    private final int capacity;
    private Map<Integer, Node> map;
    private DoublyLinkedList dll;

    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.map = new HashMap<>();
        this.dll = new DoublyLinkedList();
    }

    public int get(int key) {
        if (!map.containsKey(key)) return -1;

        Node node = map.get(key);
        dll.moveToHead(node);
        return node.value;
    }

    public void put(int key, int value) {
        if (map.containsKey(key)) {
            Node node = map.get(key);
            node.value = value;
            dll.moveToHead(node);
        } else {
            if (map.size() == capacity) {
                Node last = dll.removeLastNode();
                map.remove(last.key);
            }

            Node newNode = new Node(key, value);
            dll.addNode(newNode);
            map.put(key, newNode);
        }
    }
}
