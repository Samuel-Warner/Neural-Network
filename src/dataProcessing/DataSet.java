package dataProcessing;

// Built-in libraries
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

// Custom classes
import general.Nameable;
import general.Printable;
import general.Saveable;

public class DataSet implements Nameable, Saveable, Printable, Serializable{
	/**Class that represents a set of data.
	 * @author F225835*/
	private static final long serialVersionUID = 1177332127322832012L;
	private static final String FILE_PATH = "processedData/";
	private String name;
	private int inputSize;
	private int outputSize;
	private boolean prepared;
	private boolean logged;
	private String[] inputHeaders;
	private String[] outputHeaders;
	private float[] outmaxs,outmins,inmaxs,inmins;
	private ArrayList<DataEntry> entries;
	/**Constructor for DataSet.
	 * @param name - String, name of DataSet.
	 * @param inputSize - int, the size of inputs.
	 * @param outputSize - int, the size of outputs.*/
	public DataSet(String name, int inputSize, int outputSize) {
		this.entries = new ArrayList<DataEntry>();
		this.name = name;
		this.inputSize = inputSize;
		this.outputSize = outputSize;
		this.prepared = false;
		this.logged = false;
	}
	/**Adds an entry to the DataSet.
	 * @param intput - float[], input for DataEntry.
	 * @param output - float[], output for DataEntry.
	 * @throws IllegalArgumentException - if input and output size is not 
	 * equal to the size of the inputs and outputs of the DataSet.*/
	public void addEntry(float[] input, float[] output) throws IllegalArgumentException {
		if(input.length != this.inputSize) {
			throw new IllegalArgumentException("Incorrect input size.");
		}
		if(output.length != this.outputSize) {
			throw new IllegalArgumentException("Incorrect output size.");
		}
		this.entries.add(new DataEntry(input, output));
	}
	/**Calculates the standardDeviation of a specific field in the DataSet.
	 * @param index - int, index specific field to find the standard deviation 
	 * for.
	 * @return float, the standard deviation.*/
	public float calcStandardDeviation(int index) {
		float mean = 0;
		float variance = 0;
		// Inputs
		if(index < this.inputSize) {
			for(int j=0; j<this.entries.size(); j++) {
				mean += this.entries.get(j).getInputs()[index];
			}
			mean /= this.entries.size();
			for(int j=0; j<this.entries.size(); j++) {
				variance += Math.pow(this.entries.get(j).getInputs()[index] - mean,2);
			}
			variance /= this.entries.size();
		// Outputs
		}else {
			for(int j=0; j<this.entries.size(); j++) {
				mean += this.entries.get(j).getOutputs()[index-this.inputSize];
			}
			mean /= this.entries.size();
			for(int j=0; j<this.entries.size(); j++) {
				variance += Math.pow(this.entries.get(j).getOutputs()[index-this.inputSize] - mean,2);
			}
			variance /= this.entries.size();
		}
		float standardD = (float)Math.pow(variance, 0.5);
		return standardD;
	}
	/**Calculates the skew of the inputs and outputs.
	 * @param index - int, the index that the skew should be found at.
	 * @return float, the value of skew of a particular field.*/
	public float calcSkew(int index) {
		float mean = 0;
		float median = 0;
		// Sorts entries by a specified field
		this.sort(index);
		if(index < this.inputSize) {
			if(this.entries.size() % 2 == 0) {
				median = (this.entries.get(this.entries.size()/2-1).getInputs()[index] +
						this.entries.get(this.entries.size()/2).getInputs()[index]) / 2;
			}else {
				median = this.entries.get(this.entries.size()/2-1).getInputs()[index];
			}
		}else {
			if(this.entries.size() % 2 == 0) {
				median = (this.entries.get(this.entries.size()/2-1).getOutputs()[index - this.inputSize] +
						this.entries.get(this.entries.size()/2).getOutputs()[index - this.inputSize]) / 2;
			}else {
				median = this.entries.get(this.entries.size()/2-1).getOutputs()[index - this.inputSize];
			}
		}
		// Calculate mean and mode
		if(index < this.inputSize) {
			for(int j=0; j<this.entries.size(); j++) {
				mean += this.entries.get(j).getInputs()[index];
			}
		}else {
			for(int j=0; j<this.entries.size(); j++) {
				mean += this.entries.get(j).getOutputs()[index - this.inputSize];
			}
		}
		mean /= this.entries.size();
		float variance = 0;
		// Calculate variance
		if(index < this.inputSize) {
			for(int j=0; j<this.entries.size(); j++) {
				variance += Math.pow(this.entries.get(j).getInputs()[index] - mean,2);
			}
		}else {
			for(int j=0; j<this.entries.size(); j++) {
				variance += Math.pow(this.entries.get(j).getOutputs()[index - this.inputSize] - mean,2);
			}
		}
		
		variance /= this.entries.size();
		// Calculates skewness
		float standardD = (float)Math.pow(variance, 0.5);
		float skewness = (3 * (mean - median))/standardD;
		return skewness;
	}
	public void logTransform() throws IllegalStateException {
		if(prepared) {
			throw new IllegalStateException("Cannot perform log transform after standardisation.");
		}
		if(logged) {
			throw new IllegalStateException("Data set has already had log transfrom applied.");
		}else {this.logged = true;}
		// Performs log transformation
		for(int i=0; i<this.inputSize; i++) {logTrans(i);}
		for(int i=0; i<this.outputSize; i++) {logTrans(i + this.inputSize);}
	}
	/**Standardises entries using log transformation and changing values to 
	 * be between 0.1 and 0.9.
	 * @throws IllegalStateException, Cannot standardise a DataSet that is 
	 * already standardised.*/
	public void standardize() throws IllegalStateException {
		if(prepared) {
			throw new IllegalStateException("Should not standardise an already standardised DataSet.");
		}else {prepared = true;}
		// Calculates and sets maximum and minimum values
		calcMaxMin();
		// Standardise every entry
		for(DataEntry entry :this.entries) {
			entry.standardize(inmaxs, inmins, outmaxs, outmins);
		}
	}
	/**Performs log transformation for a specific field in every entry.
	 * @param index - int, the index of the field to perform the log 
	 * transformation on.*/
	public void logTrans(int index) {
		if(index<this.inputSize) {
			// For inputs
			for(int i=0; i<this.entries.size(); i++) {
				if(this.entries.get(i).getInputs()[index] == 0.0f) {
					this.entries.get(i).setInput(
						index, 
						(float)Math.log(
							this.entries.get(i).getInputs()[index] + 0.01f
						)
					);
					
				}else {
					this.entries.get(i).setInput(
						index, 
						(float)Math.log(this.entries.get(i).getInputs()[index])
					);
				}
			}
		}else {
			// For outputs
			for(int i=0; i<this.entries.size(); i++) {
				if(this.entries.get(i).getOutputs()[index - this.inputSize] == 0.0f) {
					this.entries.get(i).setOutput(
						index - this.inputSize, 
						(float)Math.log(
							this.entries.get(i).getOutputs()
								[index - this.inputSize] + 0.01f
						)
					);
				}else {
					this.entries.get(i).setOutput(
						index - this.inputSize, 
						(float)Math.log(
							this.entries.get(i).getOutputs()[index - this.inputSize]
						)
					);
				}				
			}
		}
	}
	/**Removes entries that either have a negative input or has and output 3 
	 * standard deviations away from the mean.*/
	public void removeOutliers() {
		// For outputs
		for(int i=0; i<this.outputSize; i++) {
			float mean = 0;
			for(int j=0; j<this.entries.size(); j++) {
				mean += this.entries.get(j).getOutputs()[i];
			}
			mean /= this.entries.size();
			float SD = this.calcStandardDeviation(i+this.inputSize);

			float upperFence = mean + (3f * (SD));
			float lowerFence = mean - (3f * (SD));
			
			for(int j=0; j<this.entries.size(); j++) {
				if((this.entries.get(j).getOutputs()[i] > upperFence ||
						this.entries.get(j).getOutputs()[i] < lowerFence)) {
					this.entries.remove(j);
					--j;
				}
			}
		}
	}
	/**Removes negative values as they are erroneous.*/
	public void removeErroneous() {
		// For inputs
		for(int i=0; i<this.inputSize; i++) {
			for(int j=0; j<this.entries.size(); j++) {
				if(this.entries.get(j).getInputs()[i] < 0) {
					this.entries.remove(j);
					--j;
				}
			}
		}
		// For inputs
		for(int i=0; i<this.outputSize; i++) {
			for(int j=0; j<this.entries.size(); j++) {
				if(this.entries.get(j).getOutputs()[i] < 0) {
					this.entries.remove(j);
					--j;
				}
			}
		}
	}
	/**Sorts the entries using header names.
	 * @param header - String, header to sort entries by.
	 * @throws IllegalArgumentException, from inputing a header which doesn't 
	 * exist.
	 * @throws Exception, from method sort.*/
	public void sort(String header) throws IllegalArgumentException {
		int inputIndex = -1;
		// For inputs
		for(int i=0;i<this.inputHeaders.length;i++) {
			if(header.equals(this.inputHeaders[i])) {
				inputIndex = i;
				break;
			}
		}
		// For outputs
		for(int i=0;i<this.outputHeaders.length;i++) {
			if(header.equals(this.outputHeaders[i])) {
				inputIndex = i + this.inputHeaders.length;
				break;
			}
		}
		if(inputIndex == -1) {
			throw new IllegalArgumentException("Header not found.");
		}
		sort(inputIndex);
	}
	/**Sorts entries by an index that is either an input or an output.
	 * @param index - int, this index to sort entries by.*/
	public void sort(int index) {
		// For inputs
		if(index < this.inputSize) {
			for(int i=0;i<this.entries.size();i++) {
				float highest = 0;
				int heighestIndex = i;
				for(int j=i;j<this.entries.size();j++) {
					if(this.entries.get(j).getInputs()[index] > highest) {
						heighestIndex = j;
						highest = this.entries.get(j).getInputs()[index];
					}
				}
				DataEntry temp = this.entries.get(heighestIndex);
				this.entries.set(heighestIndex, this.entries.get(i));
				this.entries.set(i, temp);
			}
		}else {
			// For outputs
			index -= this.inputSize;
			for(int i=0;i<this.entries.size();i++) {
				float highest = 0;
				int heighestIndex = i;
				for(int j=i;j<this.entries.size();j++) {
					if(this.entries.get(j).getOutputs()[index] > highest) {
						heighestIndex = j;
						highest = this.entries.get(j).getOutputs()[index];
					}
				}
				DataEntry temp = this.entries.get(heighestIndex);
				this.entries.set(heighestIndex, this.entries.get(i));
				this.entries.set(i, temp);
			}
		}
		
	}
	/**Calculates the maximum and minimum values for inputs and output of each 
	 * field.*/
	public void calcMaxMin() {
		// Outputs
		this.outmaxs = new float[this.outputSize];
		this.outmins = new float[this.outputSize];
		for(int i=0; i<this.outputSize; i++) {
			this.outmaxs[i] = this.entries.get(0).getOutputs()[i];
			this.outmins[i] = this.entries.get(0).getOutputs()[i];
			for(int j=0; j<this.entries.size(); j++) {
				if(this.entries.get(j).getOutputs()[i] > this.outmaxs[i]) {
					this.outmaxs[i] = this.entries.get(j).getOutputs()[i];
				}
				if(this.entries.get(j).getOutputs()[i] < this.outmins[i]) {
					this.outmins[i] = this.entries.get(j).getOutputs()[i];
				}
			}
		}
		// Inputs
		this.inmaxs = new float[this.inputSize];
		this.inmins = new float[this.inputSize];
		for(int i=0; i<this.inputSize; i++) {
			this.inmaxs[i] = this.entries.get(0).getInputs()[i];
			this.inmins[i] = this.entries.get(0).getInputs()[i];
			for(int j=0; j<this.entries.size(); j++) {
				if(this.entries.get(j).getInputs()[i] > this.inmaxs[i]) {
					this.inmaxs[i] = this.entries.get(j).getInputs()[i];
				}
				if(this.entries.get(j).getInputs()[i] < this.inmins[i]) {
					this.inmins[i] = this.entries.get(j).getInputs()[i];
				}
			}
		}
	}
	/**Splits the DataSet entries into a number of DataSet in a given ratio.
	 * @param names - String[], names of new DataSets.
	 * @param ratio - int[], ratio of how entries are split between the new DataSets.
	 * @throws IllegalArgumentException, if either the size of ratio does not equal names or from other methods.
	 * @throws IOException, from uses methods.*/
	public void split(String[] names, int[] ratio) throws IllegalArgumentException, IOException {
		if(names.length != ratio.length) {
			throw new IllegalArgumentException("Ratio of split files must be" +
					" equal to the number of requested files.");
		}
		DataSet[] newSets = new DataSet[names.length];
		for(int i=0; i<newSets.length; i++) {
			newSets[i] = new DataSet(names[i], this.inputSize, this.outputSize);
			newSets[i].setInputHeaders(this.inputHeaders);
			newSets[i].setOutputHeaders(this.outputHeaders);
			newSets[i].inmaxs = this.inmaxs;
			newSets[i].inmins = this.inmins;
			newSets[i].outmaxs = this.outmaxs;
			newSets[i].outmins = this.outmins;
			newSets[i].prepared = this.prepared;
			newSets[i].logged = this.logged;
			System.out.println(this.logged);
			
			
		}
		boolean LERFound = false; // Lowest Equivalent Ratio
		while(!LERFound) {
			int min = ratio[0];
			boolean change = false;
			for(int i=0; i<ratio.length; i++) {
				if(min > ratio[i]) {
					min = ratio[i];
				}
			}
			if(min == 1) {break;}
			for(int i=2; i<=min; i++) {
				boolean canDivide = true;
				for(int j=0; j<ratio.length; j++) {
					if(!(ratio[j]%i == 0)) {
						canDivide = false;
						break;
					}
				}
				if(canDivide) {
					change = true;
					for(int j=0; j<ratio.length; j++) {
						ratio[j] /= i;
					}
					break;
				}
			}
			if(!change) {
				LERFound = true;
			}
		}
		int[] ratioCopy = ratio.clone();
		for(DataEntry DE : this.entries) {
			for(int i=0; i<ratioCopy.length;i++) {
				if(ratioCopy[i] > 0) {
					newSets[i].addEntry(DE.getInputs(), DE.getOutputs());
					ratioCopy[i] -= 1;
					if(ratioCopy[i] == 0 && i == ratioCopy.length-1) {
						ratioCopy = ratio.clone();
					}
					break;
				}
			}
		}
		for(DataSet DS :newSets) {
			DS.save();
		}
		System.out.println("New dataset created.");
	}
	/**Sets the values for input headers.
	 * @param headers - String[], headers for DataSet inputs.
	 * @throws IllegalArgumentException, if input size is different that input 
	 * size.*/
	public void setInputHeaders(String[] headers) throws IllegalArgumentException {
		 if(headers.length == this.inputSize) {
			 this.inputHeaders = headers;
		 }else {
			 throw new IllegalArgumentException("Cannot assign input headers" +
			 		" with a different size of inputs.");
		 }
	}
	/**Sets the values for output headers.
	 * @param headers - String[], headers for DataSet output.
	 * @throws IllegalArgumentException, if input size is different that output 
	 * size.*/
	public void setOutputHeaders(String[] headers) throws IllegalArgumentException {
		 if(headers.length == this.outputSize) {
			 this.outputHeaders = headers;
		 }else {
			 throw new IllegalArgumentException("Cannot assign out headers " +
			 		"with a different size of outputs.");
		 }
	}
	/**Returns data about the outputs of the DataSet.
	 * @returns float[][], contains data about outputs in the form 
	 * {mean, standard deviation, minimum, maximum}.*/
	public float[][] getData() {
		// Mean, StandardDeviation, Min, Max
		float[][] output = new float[4][];
		float[] mins = new float[this.outputSize];
		float[] maxs = new float[this.outputSize];
		float[] means = new float[this.outputSize];
		float[] standardDeviation = new float[this.outputSize];
		for(int i=0; i<this.outputSize; i++) {
			mins[i] = this.entries.get(0).getOutputs()[i];
			maxs[i] = this.entries.get(0).getOutputs()[i];
			means[i] = 0;
			for(int j=0; j<this.entries.size(); j++) {
				if(this.entries.get(j).getOutputs()[i] < mins[i]) {
					mins[i] = this.entries.get(j).getOutputs()[i];
				}
				if(this.entries.get(j).getOutputs()[i] > maxs[i]) {
					maxs[i] = this.entries.get(j).getOutputs()[i];
				}
				means[i] += this.entries.get(j).getOutputs()[i];
			}
			means[i] /= this.entries.size();
			float variance = 0;
			for(int j=0; j<this.entries.size(); j++) {
				variance += Math.pow(this.entries.get(j).getOutputs()[i] - means[i],2);
			}
			variance /= this.entries.size();
			standardDeviation[i] = (float)Math.pow(variance, 0.5);
		}
		output[0] = means;
		output[1] = standardDeviation;
		output[2] = mins;
		output[3] = maxs;
		return output;
	}
	/**Saves the DataSet in the file FILE_PATH with the name of the DataSet 
	 * in a .txt file.
	 * @throws IOException, when directory cannot be found.*/
	@Override
	public void save() throws IOException {
		FileOutputStream FOS;
		ObjectOutputStream OOS;
		try {
			FOS = new FileOutputStream(new File(FILE_PATH+this.name+".txt"));
			OOS = new ObjectOutputStream(FOS);
		}catch(Exception e) {
			Path newFilePath = Paths.get(FILE_PATH+this.name+".txt");
		    Files.createFile(newFilePath);
		    FOS = new FileOutputStream(new File(FILE_PATH+this.name+".txt"));
			OOS = new ObjectOutputStream(FOS);
		}
		OOS.writeObject(this);
		OOS.close();
		FOS.close();
	}
	/**Prints all entries of the DataSet with the headers.*/
	@Override
	public void printObj() {
		if(this.inputHeaders != null) {
			for(int i=0; i<this.inputHeaders.length; i++) {
				System.out.print(this.inputHeaders[i]);
				if(i != this.inputHeaders.length - 1) {
					System.out.print(", ");
				}
			}
		}
		if(this.outputHeaders != null) {
			System.out.print("|");
			for(int i=0; i<this.outputHeaders.length; i++) {
				System.out.print(this.outputHeaders[i]);
				if(i != this.outputHeaders.length - 1) {
					System.out.print(", ");
				}
			}
		}
		System.out.println("");
		for(int i=0;i<this.entries.size();i++) {
			float[] inputs = this.entries.get(i).getInputs();
			float[] output = this.entries.get(i).getOutputs();
			for(int j=0;j<inputs.length;j++) {
				System.out.print(inputs[j]);
				if(j != inputs.length - 1) {
					System.out.print(", ");
				}
			}
			System.out.print("|");
			for(int j=0;j<output.length;j++) {
				System.out.print(output[j]);
				if(j != output.length - 1) {
					System.out.print(", ");
				}
			}
			System.out.println(" ");
		}
	}
	/**@return String, name of DataSet.*/
	@Override
	public String getName() {return this.name;}
	/**@return int, the input size.*/
	public int getInputSize() {return this.inputSize;}
	/**@return int, the output size.*/
	public int getOutputSize() {return this.outputSize;}
	/**@return ArrayList<DataEntry>, the entries in the DataSet.*/
	public ArrayList<DataEntry> getEntries(){return this.entries;}
	/**@return float[], the input maximums.*/
	public float[] getInMaxs() {return this.inmaxs;}
	/**@return float[], the input minimums.*/
	public float[] getInMins() {return this.inmins;}
	/**@return float[], the output maximums.*/
	public float[] getOutMaxs() {return this.outmaxs;}
	/**@return float[], the output minimums.*/
	public float[] getOutMins() {return this.outmins;}
	/**@return boolean, returns if the DataSet has been standardised.*/
	public boolean getPrepared() {return this.prepared;}
	public boolean getLogged() {return this.logged;}
	/**Static method to load a DataSet from in a directory in FILE_PATH.
	 * @param fileName - String, file name to load.
	 * @return Object, DataSet leaded from file.
	 * @throws IOException, when file not found.
	 * @throws ClassNotFoundException, when class not found in file.*/
	public static Object load(String fileName) throws IOException, ClassNotFoundException {//Do not include .txt in fileName
		FileInputStream FIS;
		ObjectInputStream OIS;
		try {
			FIS = new FileInputStream(new File(FILE_PATH+fileName+".txt"));
			OIS = new ObjectInputStream(FIS);
		}catch(Exception e) {
			throw new IOException("File not found.");
		}
		Object DE = OIS.readObject();
		OIS.close();
		FIS.close();
		return DE;
	}
}
