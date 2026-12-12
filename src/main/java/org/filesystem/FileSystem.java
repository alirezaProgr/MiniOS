package org.filesystem;

public class FileSystem {
    public Item root;
    public Item currentDir;
    public Storage storage;
    private int totalNodes;

    public FileSystem() {
        this.storage = new Storage();
        mkfs();
    }

    public String getCurrentPath() {
        return getAbsolutePath(currentDir);
    }

    public String mkfs() {
        storage.clear();
        root = new Item("/", null);
        currentDir = root;
        totalNodes = 1;
        undoTop = null; // reset undo history
        return "OK";
    }

    public String mkdir(String name) {
        if (totalNodes >= 1000) return "ERR: node limit reached";
        if (currentDir.children.find(name) != null) return "ERR: duplicate name";

        Item newDir = new Item(name, currentDir);
        currentDir.children.add(newDir);
        totalNodes++;

        // Zakhireye history baraye Undo
        saveHistory("mkdir", newDir, currentDir, "", 0);
        return "OK";
    }

    public String ls() {
        currentDir.children.sort();
        NodeList.ListNode current = currentDir.children.getHead();
        if (current == null) return "[Empty Directory]";

        StringBuilder sb = new StringBuilder();
        while (current != null) {
            Item item = current.data;
            if (item.isDir) sb.append("[D] ").append(item.name).append("\n");
            else sb.append("[F] ").append(item.name).append(" (").append(item.size).append("B)\n");
            current = current.next;
        }
        return sb.toString().trim();
    }

    private Item resolveDir(String path) {
        if (path == null || path.isEmpty()) return currentDir;
        Item curr = currentDir;
        int start = 0;
        if (path.startsWith("/")) { curr = root; start = 1; }
        String[] parts = path.substring(start).split("/");
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (p.equals("..")) {
                if (curr.parent != null) curr = curr.parent;
            } else {
                Item next = curr.children.find(p);
                if (next == null || !next.isDir) return null;
                curr = next;
            }
        }
        return curr;
    }

    public String cd(String path) {
        if (path.equals("/")) {
            currentDir = root;
            return "OK";
        }
        Item targetDir = resolveDir(path);
        if (targetDir == null) return "ERR: path not found";
        currentDir = targetDir;
        return "OK";
    }

    public String mkfile(String name, int size) {
        if (totalNodes >= 1000) return "ERR: node limit reached";
        if (size < 0) return "ERR: invalid size";
        if (currentDir.children.find(name) != null) return "ERR: duplicate name";

        int blocksNeeded = storage.getBlocksNeeded(size);
        if (!storage.allocate(blocksNeeded, name)) return "ERR: not enough space";

        Item newFile = new Item(name, size, currentDir);
        currentDir.children.add(newFile);
        totalNodes++;

        // Zakhireye history baraye Undo
        saveHistory("mkfile", newFile, currentDir, "", size);
        return "OK";
    }

    public String rm(String name) {
        Item target = currentDir.children.find(name);
        if (target == null) return "ERR: not found";

        if (target.isDir) {
            if (target.children.getSize() > 0) return "ERR: directory not empty";
        } else {
            int blocksToFree = storage.getBlocksNeeded(target.size);
            storage.free(blocksToFree, target.name);
            removeFromPrintQueue(target);
        }

        // Zakhireye history baraye Undo ghabl az hazf e nayeeb
        saveHistory("rm", target, currentDir, target.content, target.size);
        currentDir.children.remove(name);
        totalNodes--;
        return "OK";
    }

    public String write(String file, String data) {
        Item target = currentDir.children.find(file);
        if (target == null) return "ERR: not found";
        if (target.isDir) return "ERR: not a file";

        int oldBlocks = storage.getBlocksNeeded(target.size);
        int newSize = data.length();
        int newBlocks = storage.getBlocksNeeded(newSize);

        // Zakhireye vaziyate ghabli baraye Undo
        saveHistory("write", target, currentDir, target.content, target.size);

        if (newBlocks > oldBlocks) {
            int extraBlocks = newBlocks - oldBlocks;
            if (!storage.hasSpace(extraBlocks)) {
                undoTop = undoTop.next; // pop history akshezafat chun nashod
                return "ERR: not enough space";
            }
            storage.allocate(extraBlocks, target.name);
        } else if (oldBlocks > newBlocks) {
            storage.free(oldBlocks - newBlocks, target.name);
        }

        target.size = newSize;
        target.content = data;
        return "OK";
    }

    public String read(String file) {
        Item target = currentDir.children.find(file);
        if (target == null) return "ERR: not found";
        if (target.isDir) return "ERR: not a file";
        return target.content.isEmpty() ? "[File Empty]" : target.content;
    }

    public String size(String file) {
        Item target = currentDir.children.find(file);
        if (target == null) return "ERR: not found";
        if (target.isDir) return "ERR: not a file";
        return "SIZE = " + target.size + " Bytes (" + storage.getBlocksNeeded(target.size) + " Blocks)";
    }

    private String getAbsolutePath(Item item) {
        if (item == root) return "/";
        String path = "";
        Item curr = item;
        while (curr != root && curr != null) {
            path = "/" + curr.name + path;
            curr = curr.parent;
        }
        return path;
    }

    public String find(String name) {
        StringBuilder sb = new StringBuilder();
        searchTree(root, name, sb);
        return sb.length() == 0 ? "ERR: not found" : sb.toString().trim();
    }

    private void searchTree(Item current, String targetName, StringBuilder sb) {
        if (current != root && current.name.equals(targetName)) {
            sb.append(getAbsolutePath(current)).append("\n");
        }
        if (current.isDir) {
            NodeList.ListNode childNode = current.children.getHead();
            while (childNode != null) {
                searchTree(childNode.data, targetName, sb);
                childNode = childNode.next;
            }
        }
    }

    // Queue structure
    private class PrintNode {
        Item file; PrintNode next;
        PrintNode(Item file) { this.file = file; }
    }
    private PrintNode printHead = null;
    private PrintNode printTail = null;

    public void removeFromPrintQueue(Item targetFile) {
        PrintNode current = printHead, prev = null;
        while (current != null) {
            if (current.file == targetFile) {
                if (prev == null) printHead = current.next;
                else prev.next = current.next;
                if (current.next == null) printTail = prev;
            } else { prev = current; }
            current = current.next;
        }
    }

    public String print(String file) {
        Item target = currentDir.children.find(file);
        if (target == null) return "ERR: not found";
        if (target.isDir) return "ERR: not a file";

        PrintNode newNode = new PrintNode(target);
        if (printTail == null) { printHead = printTail = newNode; }
        else { printTail.next = newNode; printTail = newNode; }
        return "OK: Added to Print Queue";
    }

    public String printjob() {
        if (printHead == null) return "ERR: queue empty";
        Item toPrint = printHead.file;
        String res = "PRINTING: " + getAbsolutePath(toPrint) + " -> Content: " + toPrint.content;
        printHead = printHead.next;
        if (printHead == null) printTail = null;
        return res;
    }

    // Undo Structure
    private class UndoAction {
        String command; Item targetItem; Item parentDir; String oldContent; int oldSize; UndoAction next;
        UndoAction(String cmd, Item target, Item parent, String content, int size) {
            this.command = cmd; this.targetItem = target; this.parentDir = parent; this.oldContent = content; this.oldSize = size;
        }
    }
    private UndoAction undoTop = null;

    private void saveHistory(String cmd, Item target, Item parent, String content, int size) {
        UndoAction action = new UndoAction(cmd, target, parent, content, size);
        action.next = undoTop;
        undoTop = action;
    }

    public String undo() {
        if (undoTop == null) return "ERR: nothing to undo";

        UndoAction last = undoTop;
        undoTop = undoTop.next;

        switch (last.command) {
            case "mkdir":
            case "mkfile":
                if (!last.targetItem.isDir) {
                    storage.free(storage.getBlocksNeeded(last.targetItem.size), last.targetItem.name);
                }
                last.targetItem.parent.children.remove(last.targetItem.name);
                totalNodes--;
                break;

            case "rm":
                last.parentDir.children.add(last.targetItem);
                if (!last.targetItem.isDir) {
                    storage.allocate(storage.getBlocksNeeded(last.targetItem.size), last.targetItem.name);
                }
                totalNodes++;
                break;

            case "write":
                int currentBlocks = storage.getBlocksNeeded(last.targetItem.size);
                int oldBlocksNeeded = storage.getBlocksNeeded(last.oldSize);
                if (currentBlocks > oldBlocksNeeded) storage.free(currentBlocks - oldBlocksNeeded, last.targetItem.name);
                else if (oldBlocksNeeded > currentBlocks) storage.allocate(oldBlocksNeeded - currentBlocks, last.targetItem.name);

                last.targetItem.content = last.oldContent;
                last.targetItem.size = last.oldSize;
                break;
        }
        updateExtremes();
        return "OK: Undo successful (" + last.command + ")";
    }

    private Item biggestFile = null;
    private Item smallestFile = null;

    private void updateExtremes() {
        biggestFile = null; smallestFile = null;
        findExtremesRec(root);
    }

    private void findExtremesRec(Item current) {
        if (!current.isDir) {
            if (biggestFile == null || current.size > biggestFile.size ||
                    (current.size == biggestFile.size && getAbsolutePath(current).compareTo(getAbsolutePath(biggestFile)) < 0)) {
                biggestFile = current;
            }
            if (smallestFile == null || current.size < smallestFile.size ||
                    (current.size == smallestFile.size && getAbsolutePath(current).compareTo(getAbsolutePath(smallestFile)) < 0)) {
                smallestFile = current;
            }
        } else {
            NodeList.ListNode childNode = current.children.getHead();
            while (childNode != null) {
                findExtremesRec(childNode.data);
                childNode = childNode.next;
            }
        }
    }

    public String biggest() {
        updateExtremes();
        if (biggestFile == null) return "ERR: no files";
        return "BIGGEST: " + getAbsolutePath(biggestFile) + " (" + biggestFile.size + "B)";
    }

    public String smallest() {
        updateExtremes();
        if (smallestFile == null) return "ERR: no files";
        return "SMALLEST: " + getAbsolutePath(smallestFile) + " (" + smallestFile.size + "B)";
    }
}