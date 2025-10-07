package neuralNetwork;

// Built-in imports
import java.io.Serializable;

public class Layer implements Serializable{
	/**This class represents 1 layer in a neural network with multiple nodes.
	 * @author F225835*/
	private static final long serialVersionUID = -3733846450737348620L;
	private Node[] nodes;
	private Layer nextLayer;
	/**Constructor form class Layer.
	 * @param size - int, number of nodes in the layer.*/
	public Layer(int size) {;
		nodes = new Node[size];
		for(int i=0;i<size;i++) {nodes[i] = new Node();}
	}
	/**Runs an input through the nodes of this layer and either passes it to 
	 * the next layer or returns it.
	 * @param lastCalc - float[], the calculate output of the last layer.
	 * @return float[], output of neural network.*/
	public float[] run(float[] lastCalc) {// Excludes 1
		// Puts a 1 at the start
		float[] vector = new float[lastCalc.length + 1];
		vector[0] = 1;
		for(int i = 1; i< vector.length;i++) {vector[i] = lastCalc[i-1];}
		float[] calc = new float[this.nodes.length];
		// Calculates value of every node
		for(int i = 0; i<this.nodes.length; i++) {
			calc[i] = this.nodes[i].activation(this.nodes[i].calc(vector));
		}
		if(this.nextLayer == null) {
			return calc;
		}else {
			return this.nextLayer.run(calc);
		}
	}
	/**Takes an input and runs it on only this layer.
	 * @param lastCalc - float[], inputs to the layer.
	 * @return float[], outputs of this layer.*/
	public float[] runLayer(float[] lastCalc) {
		// Puts a 1 at the start
		float[] vector = new float[lastCalc.length + 1];
		vector[0] = 1;
		for(int i = 1; i< vector.length;i++) {vector[i] = lastCalc[i-1];}
		float[] calc = new float[this.nodes.length];
		// Calculate output of every node
		for(int i = 0; i<this.nodes.length; i++) {
			calc[i] = this.nodes[i].activation(this.nodes[i].calc(vector));
		}
		return calc;
	}
	/**Takes inputs and outputs and calculates how to weights should be 
	 * changed.
	 * @param data - float[], input for this layer.
	 * @param output - float[], output of whole neural network.
	 * @param leanringParam - float, value of learning Param.
	 * @param sigmas - float[][], */
	public float[][][] calcUpdateWeights(float[] data, float[] output, 
			float learningParam, float[][] sigmas
	) {
		
		float[] vector = new float[data.length + 1];
		// Adds 1 to start of data
		vector[0] = 1;
		for(int j = 1; j< vector.length;j++) {vector[j] = data[j-1];}
		float[] thisSigmas = sigmas[0];
		float[][] layerWeightChanges = new float[this.nodes.length][];
		// Gets weights changes for nodes of this layer
		for(int i=0;i<this.nodes.length;i++) {
			layerWeightChanges[i] = 
					this.nodes[i].calculateWeights(
							vector, learningParam, thisSigmas[i]);
		}
		if(this.nextLayer == null) {
			return new float[][][] {layerWeightChanges};
		}else {
			float[] runResult = this.runLayer(data);
			float[][] passSigmas = new float[sigmas.length-1][];
			// Removes one row of sigmas from the given sigmas
			for(int i=0; i<passSigmas.length; i++) {passSigmas[i] = sigmas[i+1];}
			float[][][] nextLayerUpdates = 
					this.nextLayer.calcUpdateWeights(runResult, output, 
							learningParam, passSigmas);
			float[][][] passWeights = new float[nextLayerUpdates.length+1][][];
			passWeights[0] = layerWeightChanges;
			for(int i=1; i<passWeights.length; i++) {
				passWeights[i] = nextLayerUpdates[i-1];
			}
			return passWeights;
		}
	}
	/**Replaces the weights of nodes in the neural network with new weights. 
	 * Recursively calls next layer.
	 * @param newWeights - float[][][], the new weights to replace the weights 
	 * in form layer, node, and weights.*/
	public void setWeights(float[][][] newWeights) {
		// Takes the first values from the array
		float[][] layerWeightChanges = newWeights[0];
		float[][][] passWeights = new float[newWeights.length-1][][];
		for(int i=0; i<passWeights.length; i++) {
			passWeights[i] = newWeights[i+1];
		}
		// Passes the new weights to all nodes for the layer
		for(int i=0; i<layerWeightChanges.length; i++) {
			this.nodes[i].setWeights(layerWeightChanges[i]);
		}
		/*If there is a next layer pass the rest of the weights to the next 
		 * layer*/
		if(this.nextLayer != null) {
			this.nextLayer.setWeights(passWeights);
		}
	}
	/**Changes the values of the weights by values given in a 3D array.
	 * @param weightUpdates - float[][][], the values to add to the weights of 
	 * the nodes, in the form layer, node, weights.*/
	public void updateWeights(float[][][] weightUpdates) {
		// Takes first 2D array of the 3D array to update the weights with
		float[][] layerWeightChanges = weightUpdates[0];
		float[][][] passWeights = new float[weightUpdates.length-1][][];
		for(int i=0; i<passWeights.length; i++) {
			passWeights[i] = weightUpdates[i+1];
		}
		// Updates the weights in the nodes by a given ammount
		for(int i=0; i<layerWeightChanges.length; i++) {
			this.nodes[i].updateWeights(layerWeightChanges[i]);
		}
		// If not last layer then pass the weights to the next layer
		if(this.nextLayer != null) {
			this.nextLayer.updateWeights(passWeights);
		}
	}
	/**Calculates the values of sigmas from all layers in the neural network.
	 * @param data - float[], information from last layer.
	 * @param output - float[], the expected output from a given input.
	 * @return float[][], the values for sigmas of every node of every layer, 
	 * in the form layer, node.*/
	public float[][] calculateSigmas(float[] data, float[] output) {
		float[] vector = new float[data.length + 1];
		// Adds 1 to start of input data
		vector[0] = 1;
		for(int j = 1; j< vector.length;j++) {vector[j] = data[j-1];}
		// Gets the values of sigmas from this layer
		float[] layerSigmas = new float[this.nodes.length];
		if(this.nextLayer == null) {
			for(int i=0;i<this.nodes.length;i++) {
				// Calculate sigmas from last layer for every node
				layerSigmas[i] = this.nodes[i].calcSigma(vector, output[i]);
			}
			float[][] returnSigmas = new float[1][];
			returnSigmas[0] = layerSigmas;
			return returnSigmas;
		}else {
			// If not last layer then gets sigmas from next layers.
			float[][] nextSigmas =  this.nextLayer.calculateSigmas(this.runLayer(data), output);
			float[] nextLayerSigma = nextSigmas[0];
			for(int i=0;i<this.nodes.length; i++) {
				for(int j=0; j<this.nextLayer.getNodes().length; j++) {
					// Calculates the sigmas from this layer from next layer
					layerSigmas[i] += 
							this.nextLayer.getNode(j).getWeight(i+1) * 
							nextLayerSigma[j] * 
							this.nodes[i].calcGradient(this.nodes[i].calc(vector));
				}
			}
			// Adds his layers sigmas to start of return sigmas and returns
			float[][] returnSigmas = new float[nextSigmas.length + 1][];
			returnSigmas[0] = layerSigmas;
			for(int i=1; i<returnSigmas.length; i++) {
				returnSigmas[i] = nextSigmas[i-1];
			}
			return returnSigmas;
		}
	}
	/**Calculate sigmas using a penalty value.Calculates the values of sigmas 
	 * from all layers in the neural network.
	 * @param data - float[], information from last layer.
	 * @param output - float[], the expected output from a given input.
	 * @param penalty - float, that penalises large weights.
	 * @return float[][], the values for sigmas of every node of every layer, 
	 * in the form layer, node.*/
	public float[][] calculateSigmas(float[] data, float[] output, float penalty) {
		float[] vector = new float[data.length + 1];
		// Adds one to start of input array
		vector[0] = 1;
		for(int j = 1; j< vector.length;j++) {vector[j] = data[j-1];}
		float[] layerSigmas = new float[this.nodes.length];
		if(this.nextLayer == null) {
			for(int i=0;i<this.nodes.length;i++) {
				// If last layer then calculates sigmas from nodes
				layerSigmas[i] = 
						this.nodes[i].calcSigma(vector, output[i], penalty);
				
			}
			float[][] returnSigmas = new float[1][];
			returnSigmas[0] = layerSigmas;
			return returnSigmas;
		}else {
			// Gets next layers sigmas
			float[][] nextSigmas =  this.nextLayer.calculateSigmas(this.runLayer(data), output);
			float[] nextLayerSigma = nextSigmas[0];
			for(int i=0;i<this.nodes.length; i++) {
				for(int j=0; j<this.nextLayer.getNodes().length; j++) {
					// Calculates this layers sigmas from next layer
					layerSigmas[i] += 
							this.nextLayer.getNode(j).getWeight(i+1) * 
							nextLayerSigma[j] * 
							this.nodes[i].calcGradient(this.nodes[i].calc(vector));
				}
			}
			// Puts sigmas to return at start of array
			float[][] returnSigmas = new float[nextSigmas.length + 1][];
			returnSigmas[0] = layerSigmas;
			for(int i=1; i<returnSigmas.length; i++) {
				returnSigmas[i] = nextSigmas[i-1];
			}
			return returnSigmas;
		}
	}
	/**Sets the last layer of the neural network as a given layer.
	 * @param nextLayer - Layer, the layer to add to end of neural network.*/
	public void setNextLayer(Layer nextLayer) {
		if(this.nextLayer == null) {this.nextLayer = nextLayer;}
		else {this.nextLayer.setNextLayer(nextLayer);}
	}
	/**Gets all weights of the neural network.
	 * @return float[][][], 3D array containing all nodes in the neural 
	 * network in the form layer, node, weights.*/
	public float[][][] getWeights() {
		float[][] layerWeightChanges = new float[this.nodes.length][];
		for(int i=0;i<this.nodes.length;i++) {
			layerWeightChanges[i] = this.nodes[i].getWeights().clone();
		}
		if(this.nextLayer == null) {
			return new float[][][] {layerWeightChanges};
		}else {
			float[][][] nextLayerUpdates = NeuralNetwork.clone(this.nextLayer.getWeights());
			float[][][] passWeights = new float[nextLayerUpdates.length+1][][];
			passWeights[0] = layerWeightChanges;
			for(int i=1; i<passWeights.length; i++) {
				passWeights[i] = nextLayerUpdates[i-1];
			}
			return passWeights;
		}
	}
	/**Calculates the effect every weights has on the output of the neural 
	 * network. Done using multiplying the sumINputWeights of next layer by 
	 * the weights of this layer.
	 * @param inputSize - int, size of last layer.
	 * @return float[], effect of every input of output.*/
	public float[] sumInputWeights(int inputSize) {
		float[] sumWeights = new float[inputSize];
		float[] nextLayerSumWeights;
		if(this.nextLayer == null) {
			nextLayerSumWeights = new float[this.nodes.length];
			for(int i=0; i<nextLayerSumWeights.length; i++) {
				nextLayerSumWeights[i] = 1;
			}
		}else {
			nextLayerSumWeights = 
					this.nextLayer.sumInputWeights(this.nodes.length);
		}
		for(int i=0; i<this.nodes.length; i++) {
			for(int j=1; j<this.nodes[i].getWeights().length; j++) {
				sumWeights[j-1] += 
						this.nodes[i].getWeight(j) * nextLayerSumWeights[i];
			}
		}
		return sumWeights;
	}
	/**Sets a random number for the initial weights of every node in the neural 
	 * network.
	 * @param lastSize - int, the size of the last layer or input size.
	 * @return int, the output size of the neural network.*/
	public int prepare(int lastSize) {
		for(Node node :this.nodes) {node.prepare(lastSize);}
		if(this.nextLayer == null) {return this.nodes.length;}
		else{return this.nextLayer.prepare(this.nodes.length);}
	}
	/**@param i - int, the node that should be returned.
	 * @return Node, ith node of this layer.*/
	public Node getNode(int i) {return this.nodes[i];}
	/**@return Nodes[], nodes of this layer*/
	public Node[] getNodes(){return this.nodes;}
	/**@return int, the number of layers in the neural network.*/
	public int getNoLayers() {
		if(this.nextLayer == null) {return 1;}
		else {return 1 + this.nextLayer.getNoLayers();}
	}
	/**@param i - int, the layer that is being requested.
	 * @return Layer, the ith Layer of the neural network.*/
	public Layer getLayerDepth(int i) {
		if(i == 0) {return this;}
		else {return this.nextLayer.getLayerDepth(i-1);}
	}
}
