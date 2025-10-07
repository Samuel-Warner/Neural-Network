package dataProcessing;

import java.io.Serializable;

public class DataEntry implements Serializable{
	/**Class to represent one entry of inputs and outputs to run of a neural 
	 * network.
	 * @author F225835*/
	private static final long serialVersionUID = -8137818109243179628L;
	float[] input;
	float[] output;
	/**Constructor for DataEntry.
	 * @param input - float[], input for data entry.
	 * @param output - float[], output for data entry.*/
	public DataEntry(float[] input, float[] output) {
		this.input = input;
		this.output = output;
	}
	/**Standardises the input and outputs of the data entry using maxes and minimums.
	 * @param inmaxs - float[], maximums for inputs.
	 * @param inmins - float[]. minimums for inputs.
	 * @param outmaxs - float[], maximums for outputs.
	 * @param outmins - float[], minimums for outputs.*/
	public void standardize(
			float[] inmaxs, float[] inmins, float[] outmaxs, float[] outmins
	) {
		for(int i=0; i<input.length; i++) {
			this.input[i] = 0.8f*((this.input[i] - inmins[i])/
					(inmaxs[i] - inmins[i])) + 0.1f;			
		}
		for(int i=0; i<output.length; i++) {
			this.output[i] = 0.8f*((this.output[i] - outmins[i])/
					(outmaxs[i] - outmins[i])) + 0.1f;			
		}
	}
	/**Sets a single input in the data entry to a new value.
	 * @param index - int, index to update.
	 * @param value -float, new laue for input at index index.*/
	public void setInput(int index, float value) {this.input[index] = value;}
	/**Sets a single output in the data entry to a new value.
	 * @param index - int, index to update.
	 * @param value -float, new laue for input at index index.*/
	public void setOutput(int index, float value) {this.output[index] = value;}
	/**@return float, the inputs of the data entry.*/
	public float[] getInputs() {return this.input;}
	/**@return float[], the outputs of the data entry.*/
	public float[] getOutputs() {return this.output;}
}
