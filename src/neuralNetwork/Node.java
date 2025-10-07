package neuralNetwork;

// Build-in library
import java.io.Serializable;

public class Node implements Serializable{
	/**Class that represents a node in the neural network.
	 * @author F225835*/
	private static final long serialVersionUID = -5577326469700978504L;
	private float[] weights;
	/**Constructor for Node class.*/
	public Node() {weights = new float[0];}
	/**Calculate the output of the node given the last layer of the neural network.
	 * @param lastCalcLayer - float[], last value of neural network.
	 * @return float, the output of the node without activation function.*/
	public float calc(float[] lastCalcLayer) {
		if(lastCalcLayer.length == weights.length) {
			float dotP = dot(lastCalcLayer, this.weights);
			return dotP;
		}else {
			return 0;
		}
	}
	/**Activation of the neural network, can only uses sigmoid function.
	 * @param sum - float, output of node.
	 * @return float, the output of the activation function applied to sum.*/
	public float activation(float sum) {
		return (float)(1/(1 + Math.pow(Math.E, -sum)));
	}
	/**Calculates the gradient of the node given the un-activated output of 
	 * the node.
	 * @param sum - float, un-activated output of node.
	 * @return float, gradient of sigmoid function at point sum.*/
	public float calcGradient(float sum) {
		return (float)(activation(sum) * (1 - activation(sum)));
	}
	/**Changes the values of weights by a given value.
	 * @param weightChange - float[], values to change the weights by.*/
	public void updateWeights(float[] weightChange) {//
		for(int i=0;i<this.weights.length; i++) {
			this.weights[i] += weightChange[i];
		}
	}
	/**Calculate the change in weights using sigma, learningParam, and 
	 * calculate value of the last layer.
	 * @param lastCalcLayer - float[], the calculate value from the last layer.
	 * @param learningParam - float, the learning parameter.
	 * @param sigmaValue - float, sigma value for the node.
	 * @return float[], calculate change from weights of this node.*/
	public float[] calculateWeights(float[] lastCalcLayer, float learningParam, float sigmaValue) {
		float[] weightChange = new float[this.weights.length];
		for(int i=0;i<this.weights.length; i++) {
			weightChange[i] = sigmaValue * learningParam * lastCalcLayer[i];
		}
		return weightChange;
	}
	/**Calculates the value of sigma for the node for the last layer.
	 * @param lastCalcLayer - float[], the output of the last layer.
	 * @param expected - float , expected value for the node.
	 * @return float, sigma for the node.*/
	public float calcSigma(float[] lastCalcLayer, float expected) {
		float calc = calc(lastCalcLayer);
		return (expected - activation(calc)) * (calcGradient(calc));
	}
	/**Calculates the value of sigma for the node for the last layer. Has a 
	 * penalty to reduce the size of large weights.
	 * @param lastCalcLayer - float[], the output of the last layer.
	 * @param expected - float, expected value for the node.
	 * @param penalty - float, penalty to reduce the size of weights. 
	 * @return float, sigma for the node.*/
	public float calcSigma(float[] lastCalcLayer, float expected, float penalty) {
		float calc = calc(lastCalcLayer);
		return (expected - activation(calc) + penalty) * (calcGradient(calc));
	}
	/**Sets the initial weights of the node.
	 * @param lastLayerSize - int, the size of the last layer.*/
	public void prepare(int lastLayerSize) {
		// lastLayerSize does not include bias
		weights = new float[lastLayerSize + 1];
		float minMax = (float)2f/(float)lastLayerSize;
		for(int i=0;i<this.weights.length;i++) {
			this.weights[i] = (float)((Math.random() * (2 * minMax) - minMax));
		}
	}
	/**Sets the values of weights from a given array.
	 * @param newWeights - float[], new values for weights.*/
	public void setWeights(float[] newWeights) {
		for(int i=0; i<this.weights.length; i++) {
			this.weights[i] = newWeights[i];
		}
	}
	/**@return float[], copy of weights from this nodes.*/
	public float[] getWeights() {return this.weights.clone();}
	/**@param i - int, index of weight to fetch.
	 * @return float, the ith weight of the node.*/
	public float getWeight(int i) {return this.weights[i];}
	/**Static function to apply dot product to two arrays of same size.
	 * @param vector1 - float[], array 1 to multiply.
	 * @param vector2 - float[], array 2 to multiply.*/
	public static float dot(float[] vector1, float[] vector2) {
		if(vector1.length == vector2.length) {
			float output = 0;
			for(int i = 0; i<vector1.length; i++) {
				output += vector1[i] * vector2[i];
			}
			return output;
		}
		return 0f;
	}
}
