/**
 * Class that implements a red-black tree which implements the MyMap interface.
 * @author Aaron Keith-Akins
 */
public class RBTreeMap<K extends Comparable<K>, V> extends BSTreeMap<K, V>
        implements MyMap<K, V>
{

    /**
     * Creates an empty red-black tree map.
     */
    public RBTreeMap() { }

    /**
     * Creates a red-black tree map from the array of key-value pairs.
     * @param elements an array of key-value pairs
     */
    public RBTreeMap(Pair<K, V>[] elements) {
        insertElements(elements);
    }

    /**
     * Creates a red-black tree map of the given key-value pairs.
     * @param elements an array of key-value pairs
     */
    public RBTreeMap(Pair<K, V>[] elements, boolean sorted)
    {
        if (!sorted)
        {
            insertElements(elements);
        }
        else
        {
            root = createBST(elements, 0, elements.length - 1);
        }
    }

    /**
     * Recursively constructs a balanced binary search tree
     * @param pairs an array of <K, V> pairs sorted by key
     * @param low   the low index of the array of elements
     * @param high  the high index of the array of elements
     * @return      the root of the balanced tree of pairs
     */
    protected Node<K, V> createBST(Pair<K, V>[] pairs, int low, int high)
    {
        return createBSTHelper(
                pairs, low, high, null, 0,
                (int)(Math.log(pairs.length + 1) / Math.log(2)));
    }

    private Node<K, V> createBSTHelper(
            Pair<K, V>[] pairs, int low, int high, Node<K, V> parent, int level,
            int redLevel)
    {
        if (low > high)
        {
            return null;
        }
        int mid = low + (high - low) / 2;
        Pair<K, V> pair = pairs[mid];
        RBNode<K, V> node = new RBNode<>(pair.key, pair.value);
        node.color = (level == redLevel) ? RBNode.RED : RBNode.BLACK;
        node.setParent(parent);
        node.setLeft(
            createBSTHelper(
                    pairs, low, mid - 1, node, level + 1, redLevel));
        node.setRight(
            createBSTHelper(
                    pairs, mid + 1, high, node, level + 1, redLevel));
        size++;
        return node;
    }

    /**
     * Associates the specified value with the specified key in this map.
     * @param key   the key with which the specified value is to be associated
     * @param value the value to be associated with the specified key
     * @return the previous value associated with key, or null if there was no
     *         mapping for key
     */
    @Override
    public V put(K key, V value)
    {
        Node<K, V> x = root, y = null;
        while (x != null)
        {
            y = x;
            int comparison = key.compareTo(x.key);
            if (comparison < 0)
            {
                x = x.getLeft();
            }
            else if (comparison > 0)
            {
                x = x.getRight();
            }
            else
            {
                V oldValue = x.value;
                x.value = value;
                return oldValue;
            }
        }
        RBNode<K, V> z = new RBNode<>(key, value);
        z.setParent(y);
        if (y == null)
        {
            root = z;
        }
        else if (key.compareTo(y.key) < 0)
        {
            y.setLeft(z);
        }
        else
        {
            y.setRight(z);
        }
        insertFixup(z);
        size++;
        return null;
    }

    /**
     * Removes the mapping for a key from this map if it is present.
     * @param key key whose mapping is to be removed from the map
     * @return the previous value associated with key, or null if there was no
     *         mapping for key
     */
    @Override
    public V remove(K key)
    {
        RBNode<K, V> z = (RBNode<K, V>) iterativeSearch(key);
        if (z == null)
        {
            return null;
        }
        V oldValue = z.value;
        RBNode<K, V> y = z;
        byte originalColor = y.color;
        RBNode<K, V> x;
        RBNode<K, V> xParent;
        if (z.getLeft() == null)
        {
            x = z.getRight();
            xParent = z.getParent();
            transplant(z, z.getRight());
        }
        else if (z.getRight() == null)
        {
            x = z.getLeft();
            xParent = z.getParent();
            transplant(z, z.getLeft());
        }
        else
        {
            y = (RBNode<K, V>) treeMinimum(z.getRight());
            originalColor = y.color;
            x = y.getRight();
            if (y.getParent() == z)
            {
                xParent = y;
                if (x != null)
                {
                    x.setParent(y);
                }
            }
            else
            {
                xParent = y.getParent();
                transplant(y, y.getRight());
                y.setRight(z.getRight());
                y.getRight().setParent(y);
            }
            transplant(z, y);
            y.setLeft(z.getLeft());
            y.getLeft().setParent(y);
            y.color = z.color;
        }
        size--;
        if (originalColor == RBNode.BLACK)
        {
            deleteFixup(x, xParent);
        }
        return oldValue;
    }

    private void deleteFixup(RBNode<K, V> x, RBNode<K, V> parent)
    {
        while (x != root && colorOf(x) == RBNode.BLACK)
        {
            if (x == leftOf(parent))
            {
                RBNode<K, V> sibling = rightOf(parent);
                if (colorOf(sibling) == RBNode.RED)
                {
                    sibling.color = RBNode.BLACK;
                    parent.color = RBNode.RED;
                    leftRotate(parent);
                    sibling = rightOf(parent);
                }
                if (colorOf(leftOf(sibling)) == RBNode.BLACK &&
                        colorOf(rightOf(sibling)) == RBNode.BLACK)
                {
                    if (sibling != null)
                    {
                        sibling.color = RBNode.RED;
                    }
                    x = parent;
                    parent = x.getParent();
                }
                else
                {
                    if (colorOf(rightOf(sibling)) == RBNode.BLACK)
                    {
                        if (leftOf(sibling) != null)
                        {
                            leftOf(sibling).color = RBNode.BLACK;
                        }
                        if (sibling != null)
                        {
                            sibling.color = RBNode.RED;
                            rightRotate(sibling);
                        }
                        sibling = rightOf(parent);
                    }
                    if (sibling != null)
                    {
                        sibling.color = parent.color;
                    }
                    parent.color = RBNode.BLACK;
                    if (rightOf(sibling) != null)
                    {
                        rightOf(sibling).color = RBNode.BLACK;
                    }
                    leftRotate(parent);
                    x = (RBNode<K, V>) root;
                }
            }
            else
            {
                RBNode<K, V> sibling = leftOf(parent);
                if (colorOf(sibling) == RBNode.RED)
                {
                    sibling.color = RBNode.BLACK;
                    parent.color = RBNode.RED;
                    rightRotate(parent);
                    sibling = leftOf(parent);
                }
                if (colorOf(rightOf(sibling)) == RBNode.BLACK &&
                        colorOf(leftOf(sibling)) == RBNode.BLACK)
                {
                    if (sibling != null)
                    {
                        sibling.color = RBNode.RED;
                    }
                    x = parent;
                    parent = x.getParent();
                }
                else
                {
                    if (colorOf(leftOf(sibling)) == RBNode.BLACK)
                    {
                        if (rightOf(sibling) != null)
                        {
                            rightOf(sibling).color = RBNode.BLACK;
                        }
                        if (sibling != null)
                        {
                            sibling.color = RBNode.RED;
                            leftRotate(sibling);
                        }
                        sibling = leftOf(parent);
                    }
                    if (sibling != null)
                    {
                        sibling.color = parent.color;
                    }
                    parent.color = RBNode.BLACK;
                    if (leftOf(sibling) != null)
                    {
                        leftOf(sibling).color = RBNode.BLACK;
                    }
                    rightRotate(parent);
                    x = (RBNode<K, V>) root;
                }
            }
        }
        if (x != null)
        {
            x.color = RBNode.BLACK;
        }
    }

    private byte colorOf(RBNode<K, V> node)
    {
        return node == null ? RBNode.BLACK : node.color;
    }

    private RBNode<K, V> leftOf(RBNode<K, V> node)
    {
        return node == null ? null : node.getLeft();
    }

    private RBNode<K, V> rightOf(RBNode<K, V> node)
    {
        return node == null ? null : node.getRight();
    }


    private void insertFixup(RBNode<K, V> z)
    {
        while (z != root && z.getParent().color == RBNode.RED)
        {
            if (z.getParent() == z.getParent().getParent().getLeft())
            {
                RBNode<K, V> y = z.getParent().getParent().getRight();
                if (y != null && y.color == RBNode.RED)
                {
                    z.getParent().color = RBNode.BLACK;
                    y.color = RBNode.BLACK;
                    z.getParent().getParent().color = RBNode.RED;
                    z = z.getParent().getParent();
                }
                else
                {
                    if (z == z.getParent().getRight())
                    {
                        z = z.getParent();
                        leftRotate(z);
                    }
                    z.getParent().color = RBNode.BLACK;
                    z.getParent().getParent().color = RBNode.RED;
                    rightRotate(z.getParent().getParent());
                }
            }
            else
            {
                RBNode<K, V> y = z.getParent().getParent().getLeft();
                if (y != null && y.color == RBNode.RED)
                {
                    z.getParent().color = RBNode.BLACK;
                    y.color = RBNode.BLACK;
                    z.getParent().getParent().color = RBNode.RED;
                    z = z.getParent().getParent();
                }
                else
                {
                    if (z == z.getParent().getLeft())
                    {
                        z = z.getParent();
                        rightRotate(z);
                    }
                    z.getParent().color = RBNode.BLACK;
                    z.getParent().getParent().color = RBNode.RED;
                    leftRotate(z.getParent().getParent());
                }
            }
        }
        ((RBNode<K, V>)root).color = RBNode.BLACK;
    }

    private void leftRotate(Node<K, V> x)
    {
        Node<K, V> y = x.getRight();
        x.setRight(y.getLeft());
        if (y.getLeft() != null)
        {
            y.getLeft().setParent(x);
        }
        y.setParent(x.getParent());
        if (x.getParent() == null)
        {
            root = y;
        }
        else if (x == x.getParent().getLeft())
        {
            x.getParent().setLeft(y);
        }
        else
        {
            x.getParent().setRight(y);
        }
        y.setLeft(x);
        x.setParent(y);
    }

    private void rightRotate(Node<K, V> x)
    {
        Node<K, V> y = x.getLeft();
        x.setLeft(y.getRight());
        if (y.getRight() != null)
        {
            y.getRight().setParent(x);
        }
        y.setParent(x.getParent());
        if (x.getParent() == null)
        {
            root = y;
        }
        else if (x == x.getParent().getRight())
        {
            x.getParent().setRight(y);
        }
        else
        {
            x.getParent().setLeft(y);
        }
        y.setRight(x);
        x.setParent(y);
    }
}
