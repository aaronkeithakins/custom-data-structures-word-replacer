/**
 * Class for encapsulating a key-value pair.
 * @author Aaaron Keith-Akins
 */
public class Pair<K, V>
{
    K key;
    V value;

    /**
     * Creates a key-value pair.
     * @param key   the specified key to encapsulate
     * @param value the value to associate with the key
     */
    Pair(K key, V value)
    {
        this.key = key;
        this.value = value;
    }
}
