import java.util.ArrayList;
import java.util.List;

/**
 * A table has a name, a schema and a list of tuples
 */
public class Table implements ITable {
    private String name;
    private List<ITuple> tuples;
    private ISchema schema;

    /**
     * constructor
     * @param name
     * @param schema
     */
    public Table(String name, ISchema schema) {

    }

    /**
     * Returns the table name
     * @return
     */
    @Override
    public String getName() {

    }

    /**
     * adds a tuple to the table
     * @param tuple
     */
    @Override
    public void addTuple(ITuple tuple) {

    }

    /**
     * Returns the list of tuples
     * @return
     */
    @Override
    public List<ITuple> getTuples() {

    }

    /**
     * Returns the table schema
     * @return
     */
    @Override
    public ISchema getSchema() {

    }

    /**
     * Returns the table name and tuples as string for debugging purposes (if needed)
     * @return
     */
    @Override
    public String toString() {

    }

    /**
     * Compares two tables for equality
     * Two tables are equal if (b) their schema match and (b) they contain the same tuples
     * Tables are considered as sets in database theory, so the comparison is set based and not array based, i.e. order doesn't matter
     * @param obj
     * @return
     */
    @Override
    public boolean equals(Object obj) {

    }

    /**
     * Computes the hashcode of the table using its tuples
     * @return
     */
    @Override
    public int hashCode() {

    }
}
