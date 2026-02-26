package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages a collection of returns in the warehouse management system.
 */
public class Returns {
    private List<Return> returns;
    private ReturnFactory returnFactory;

    /**
     * Constructs a new Returns instance with an empty list of returns.
     */
    public Returns() {
        this.returns = new ArrayList<>();
        this.returnFactory = new ReturnFactory();
    }

    /**
     * Returns an unmodifiable list of all returns.
     *
     * @return an unmodifiable list containing all returns
     */
    public List<Return> getReturns() {
        return Collections.unmodifiableList(returns);
    }

    /**
     * Adds a return directly to the collection.
     * Useful for testing scenarios where Return objects are already created.
     *
     * @param returnItem the return to add
     */
    public void addReturn(Return returnItem) {
        if (returnItem == null) {
            throw new IllegalArgumentException("Return cannot be null");
        }
        returns.add(returnItem);
    }

    /**
     * Loads a return from the provided array of return data and adds it to the collection.
     *
     * @param returnData array containing return data
     */
    public void loadReturn(String[] returnData) {
        if (returnData == null) {
            throw new IllegalArgumentException("Return data cannot be null");
        }

        Return ret = returnFactory.create(returnData);
        returns.add(ret);
    }

    public void clearReturns() {
        returns.clear();
    }
}
