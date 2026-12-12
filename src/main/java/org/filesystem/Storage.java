package org.filesystem;

public class Storage {
    // String be jaye boolean: null ya'ni khali, va agar por bashe name/ID file ro نگه می‌داره
    private final String[][] grid = new String[128][128];
    private int freeBlocks = 128 * 128;

    public int getBlocksNeeded(int size) {
        if (size == 0) return 0;
        return (size + 31) / 32;
    }

    public boolean hasSpace(int blocksNeeded) {
        return freeBlocks >= blocksNeeded;
    }

    // Ezafeh kardan e fileId baraye rang-amizi monhaser-be-fard
    public boolean allocate(int blocksNeeded, String fileId) {
        if (!hasSpace(blocksNeeded)) return false;

        int allocated = 0;
        for (int i = 0; i < 128 && allocated < blocksNeeded; i++) {
            for (int j = 0; j < 128 && allocated < blocksNeeded; j++) {
                if (grid[i][j] == null) {
                    grid[i][j] = fileId;
                    allocated++;
                }
            }
        }
        freeBlocks -= blocksNeeded;
        return true;
    }

    // Azad sazi block haye makhsoos be haman file
    public void free(int blocksToFree, String fileId) {
        int freed = 0;
        for (int i = 0; i < 128 && freed < blocksToFree; i++) {
            for (int j = 0; j < 128 && freed < blocksToFree; j++) {
                if (fileId.equals(grid[i][j])) {
                    grid[i][j] = null;
                    freed++;
                }
            }
        }
        // Backup cleanup baraye etminan az azadsazi space
        if (freed < blocksToFree) {
            for (int i = 0; i < 128 && freed < blocksToFree; i++) {
                for (int j = 0; j < 128 && freed < blocksToFree; j++) {
                    if (grid[i][j] != null) {
                        grid[i][j] = null;
                        freed++;
                    }
                }
            }
        }
        freeBlocks = Math.min(128 * 128, freeBlocks + blocksToFree);
    }

    public void clear() {
        for (int i = 0; i < 128; i++) {
            for (int j = 0; j < 128; j++) {
                grid[i][j] = null;
            }
        }
        freeBlocks = 128 * 128;
    }

    public String[][] getGrid() {
        return this.grid;
    }
}