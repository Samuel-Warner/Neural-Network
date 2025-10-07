package neuralNetwork;

// Built-in imports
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

// Custom imports
import dataProcessing.DataEntry;
import dataProcessing.DataSet;
import dataProcessing.ExcelSaver;
import general.Nameable;
import general.Printable;
import general.Saveable;


public class NeuralNetwork implements Nameable, Printable, Saveable, Serializable{
	/**This class is used to represent neural networks. It is made up of a 
	 * number of layers which have a number of nodes in it.
	 * @author F225835*/
	private static final long serialVersionUID = -944128554908003082L;
	private static final String FILE_PATH = "neuralNetwork/";
	
	public static final int ANNEALING = 0;
	public static final int BATCH = 1;
	public static final int BATCHMINI = 2;
	public static final int BOLDDRIVER = 3;
	public static final int MOMENTUM = 4;
	public static final int WEIGHTDECAY = 5;
	
	private Layer startLayer;
	private String name;
	private int inputSize;
	private int outputSize;
	private boolean logged;
	private boolean ready;
	private boolean annealing;
	private boolean batch;
	private boolean batchMini;
	private boolean boldDriver;
	private boolean momentum;
	private boolean weightDecay;
	
	private float[] inmaxs, inmins, outmaxs, outmins;
	/**Constructor for neural network.
	 * @param name - String, name of neural network used to identify it.
	 * @param inputSize - int, the size of inputs*/
	public NeuralNetwork(String name, int inputSize) {
		this.name = name;
		this.inputSize = inputSize;
		ready = false;
		batch = false;
		batchMini = false;
		annealing = false;
		weightDecay = false;
		boldDriver = false;
		momentum = false;
		logged = false;
	}
	/**Runs inputs on standardised inputs and returns output of the neural 
	 * network.
	 * @param input - float[], input values.
	 * @return float[], output values.
	 * @throws IllegalStateException - if neural network is not ready to run.
	 * @throws IllegalArgumentException - if input size incorrect.
	 * */
	public float[] run(float[] input) throws IllegalArgumentException, IllegalStateException{
		if(ready) {
			if(input.length == inputSize) {
				float[] result = startLayer.run(input);
				return result;
			}else {
				throw new IllegalArgumentException("Incorrect size of input.");
			}
		}
		throw new IllegalStateException("Cannot run unready neural network.");
	}
	/**Converts inputs to standardised form then runs it on the neural network.
	 * @param input - float[], input values.
	 * @return float[], output values.
	 * @throws Exception - from rum method.*/
	public float[] runReal(float[] input, boolean prepared, boolean logged) throws Exception{
		// Creates a new array so that editing one doesn't effect the other
		float[] newInput = input.clone();
		if(!prepared) {
			if(inmins != null) {
				for(int i=0; i<input.length; i++) {
					if(this.logged && !logged) {
						if(newInput[i] == 0) {
							newInput[i] = (float)Math.log(newInput[i] + 0.001f);
						}else {
							newInput[i] = (float)Math.log(newInput[i]);
						}
					}
					newInput[i] = 0.8f*((newInput[i] - inmins[i])/
							(inmaxs[i] - inmins[i])) + 0.1f;	
				}
			}
		}
		float[] result = run(newInput);
		if(outmins != null) {
			result = unstandardiseOutput(result);
		}
		return result;
	}
	/**Sets the initial weights of a neural network.
	 * @throws Exception - If neural network has now layers.*/
	public void prepare() throws Exception {
		if(this.startLayer != null) {
			this.outputSize = this.startLayer.prepare(this.inputSize);
			ready = true;
		}else {
			throw new Exception("Cannot prepare a neural network that is no " +
					"layers.");
		}
	}
	/**Adds a new layer to the end of the neural network.
	 * @param newL - Layer, the new layer to add.*/
	public void addLayer(Layer newL) {
		ready = false;
		if(this.startLayer == null) {this.startLayer = newL;}
		else {this.startLayer.setNextLayer(newL);}
		
	}
	/**Modifies the weights of a neural network to model a problem, estimates 
	 * some values for modifications.
	 * @param DS - DataSet used to train the neural network.
	 * @param validationSet - DataSet used to check that the neural network is 
	 * not over fitting.
	 * @param learningParam - float, starting learning parameter.
	 * @param iterations - int, ideal number of iterations to train for.
	 * @throws Exception - Various errors with inputs. */
	public void train(
			DataSet DS, DataSet validationSet, float learningParam, 
			int iterations, boolean saveExcel
	) throws Exception {
		this.train(
				DS, validationSet, learningParam, iterations, 
				learningParam * 3, learningParam / 10, 
				learningParam / 10, DS.getEntries().size()/10, iterations/20,
				saveExcel
		);
	}
	/**Modifies the weights of a neural network to model a problem.
	 * @param DS - DataSet used to train the neural network.
	 * @param validationSet - DataSet used to check that the neural network is 
	 * not over fitting.
	 * @param learningParam - float, starting learning parameter.
	 * @param iterations - int, ideal number of iterations to train for.
	 * @param maxLP - float, maximum value for learning parameter.
	 * @param minLP - float, minimum value for learning parameter.
	 * @param endLP - float, the ideal last value for learning parameter.
	 * @param minBatchSize - int, the size of a mini batch if it is used.
	 * @param validationIterations - int, number of iterations to make check for iteration.
	 * @throws Exception - Various errors with inputs.*/
	public void train(
			DataSet DS, DataSet validationSet, float learningParam, 
			int iterations, float maxLP, float minLP,
			float endLP, int miniBatchSize, int validationIterations,
			boolean saveExcel
	) throws Exception {
		String throwError = "";
		if(!ready) {
			throwError += "Neural network not prepared.\n";
		}
		if(DS.getInputSize() != this.inputSize) {
			throwError += "DataSet input size doesn't match neural network.\n";
		}
		if(DS.getOutputSize() != this.outputSize) {
			throwError += "DataSet output size doesn't match neural network.\n";
		}
		if(!DS.getPrepared()) {
			throwError += "Training DataSet must be standardised to train.\n";
		}
		if(!throwError.equals("")) {throw new Exception(throwError);}
		
		float startLP = learningParam;
		float actualLP = learningParam; // Actual values for learning parameter
		float LPMultiplier = 1; // Multiplier for bold driving
		this.inmaxs = DS.getInMaxs(); // The maximum value for input[i]
		this.inmins = DS.getInMins(); // The minimum value for input[i]
		this.outmaxs = DS.getOutMaxs(); // The maximum value for output[i]
		this.outmins = DS.getOutMins(); // The minimum value for output[i]
		this.logged = DS.getLogged();
		// Copy of last weights
		float[][][] lastWeights = clone(this.startLayer.getWeights()); 
		//Copy of the last weight changes for each epoch
		float[][][] lastWeightChanges = new float[0][][]; 
		
		int countEpochs = 0; // Counts the number of epoch for validation
		//Counts the number of entries ran in a batch for mini batches
		int countEntries = 0; 
		int countBar = 0; // Counts the number of iterations for the loading bar
		// For saving error data to excel file
		String[] headers = new String[] {
				"Epoch", "Root mean squared error", 
				"Mean squared relative error", "Coefficient of efficiency", 
				"R-Squared"
		};
		float[][] errorValuesSaved = new float[1001][];
		int errorValuesPtr = 0;
		
		float[][] allErrorValues =  this.calcError(validationSet, false);
				
		float[] calcError = allErrorValues[0];
		float lastError = 0; // Last calculated error
		for(float error :calcError) {lastError += error;}
		for(int j=0;j<iterations;j++) {
			if(countBar > iterations/20) {countBar = 0;System.out.print("|");}
			if(saveExcel && j % (iterations / 1000) == 0) {
				allErrorValues =  this.calcError(validationSet, false);
				float[]errorValuestoAdd = new float[allErrorValues.length+1];
				errorValuestoAdd[0] = j;
				for(int q=1; q<allErrorValues.length+1; q++) {
					errorValuestoAdd[q] = allErrorValues[q-1][0];
				}
				errorValuesSaved[errorValuesPtr] = errorValuestoAdd;
				++errorValuesPtr;
			}
			++countBar;
			if(annealing) {
				/*Changes actual learning parameter based on modification of 
				 * annealing. j is current epoch, iterations is max number of 
				 * epochs*/
				actualLP = (float)(endLP + (startLP - endLP)*
					(1 - 
						(1/
							(1 + Math.pow(
									Math.E, 10 - ((20 * j)/iterations)
							))
						)
					)
				);
			}else {actualLP = learningParam;}
			if(boldDriver) {
				/*Changes actual learning parameter based on modification 
				 * bold driver. Multiplies the learning parameter by a value 
				 * that is calculated elsewhere.*/
				actualLP *= LPMultiplier;
				if(actualLP < minLP) {actualLP = minLP;}
				else if(actualLP > maxLP) {actualLP = maxLP;}
			}
			++countEpochs;
			if(countEpochs > validationIterations) {
				// Runs validation checks
				countEpochs=0;
				
				allErrorValues =  this.calcError(validationSet, false);
				calcError = allErrorValues[0];
				
				float sumCalcError = 0;
				for(float error :calcError) {sumCalcError += error;}
				if(boldDriver) {
					/*Modifies learning parameter by a multiple depending on 
					 * if accuracy is increasing or decreasing.*/
					if(lastError <= sumCalcError) {
						this.startLayer.setWeights(clone(lastWeights));
						LPMultiplier *= 0.7;
					}else {
						lastError = sumCalcError;
						LPMultiplier *= 1.05;
						lastWeights = clone(this.startLayer.getWeights());
					}
				}else {
					if(lastError * 1.01 <= sumCalcError) {
						this.startLayer.setWeights(clone(lastWeights));
						System.out.print("\nModel no longer improving.");
						break;
					}else {
						lastError = sumCalcError;
					}
				}
			}
			float[][][] batchValues = new float[0][][];
			for(DataEntry DE : DS.getEntries()) {
				float[][] sigmas;
				float penalty = this.calcOmega() / (actualLP * j);
				if(weightDecay) {
					/*If weight decay active ads a penalty to calculating 
					 * sigma depending on the size of the weights.*/
					sigmas = this.startLayer.calculateSigmas(
							DE.getInputs(), DE.getOutputs(), penalty);
				}else {
					sigmas = this.startLayer.calculateSigmas(
							DE.getInputs(), DE.getOutputs());
				}
				
				float[][][] updateWeights = clone(
						this.startLayer.calcUpdateWeights(
								DE.getInputs(), DE.getOutputs(), 
								actualLP, sigmas));
				if(momentum) {
					/*If momentum active adds the change in weight changes to 
					 * the weights multiplied by 0.5.*/
					if(!(lastWeightChanges.length == 0)) {
						for(int x=0; x<updateWeights.length; x++) {
							for(int y=0; y<updateWeights[x].length; y++) {
								for(int z=0; z<updateWeights[x][y].length; z++) {
									updateWeights[x][y][z] += 0.5 * 
											(updateWeights[x][y][z] - 
											lastWeightChanges[x][y][z]);
								}
							}
						}
					}
					lastWeightChanges = clone(updateWeights);
				}
				if(!this.batch) {this.startLayer.updateWeights(updateWeights);}
				else {
					/*If batch add change of weights to batchValues to be 
					 * updated together.*/
					if(batchValues.length == 0) {
						batchValues = clone(updateWeights);
					}else {
						for(int x=0; x<batchValues.length; x++) {
							for(int y=0; y<batchValues[x].length; y++) {
								for(int z=0; z<batchValues[x][y].length; z++) {
									batchValues[x][y][z] += updateWeights[x][y][z];
								}
							}
						}
					}
					if(this.batchMini && batchValues.length != 0) {
						/*If mini batches enabled then updated weights per 
						 * mini batch*/
						++countEntries;
						if(countEntries > miniBatchSize) {
							countEntries = 0;
							this.startLayer.updateWeights(batchValues);
							batchValues = new float[0][][];
						}
					}
				}
			}
			// If batches enabled update weights in a batch
			if(this.batch && batchValues.length != 0) {
				this.startLayer.updateWeights(batchValues);
			}
		}
		/*Checks if error has increased and reverts to previous weights if got 
		 * worse.*/
		calcError = this.calcError(validationSet, false)[0];
		float sumCalcError = 0;
		for(float error :calcError) {sumCalcError += error;}
		if(lastError <= sumCalcError) {
			this.startLayer.setWeights(clone(lastWeights));
		}
		System.out.println("\nCompleted");
		if(saveExcel) {
			new ExcelSaver(headers, errorValuesSaved);
		}
	}
	/**Calculates the root mean squared error, mean squared relative error, 
	 * coefficient of efficiency, and R-Sqaured of a model based on a 
	 * unstandardised test set.
	 * @param DS - DataSet, used to calculate values.
	 * @return float[][], values used to evaluate a model.
	 * @throws Exception - From other methods.*/
	public float[][] calcError(DataSet DS, boolean saveExcel) throws Exception {
		String[] headers;
		float[][] savedToFile;
		headers = new String[] {"Actual", "Calculated"};
		savedToFile = new float[DS.getEntries().size()][];
		
		float[] RMSE = new float[DS.getOutputSize()]; // Root mean squared error
		float[] MSRE = new float[DS.getOutputSize()]; // Mean squared relative error
		float[] CE = new float[DS.getOutputSize()]; // Coefficient of efficiency
		float[] CETop = new float[DS.getOutputSize()]; 
		float[] CEBottom = new float[DS.getOutputSize()];
		float[] RSqr = new float[DS.getOutputSize()]; // R-Squared (Coefficient of Determination)
		float[] RSqrTop = new float[DS.getOutputSize()];
		float[] RSqrBottomLeft = new float[DS.getOutputSize()];
		float[] RSqrBottomRight = new float[DS.getOutputSize()];
		float[][] calculatedOutputs = 
				new float[DS.getEntries().size()][DS.getOutputSize()];
		float[] calcOutMean = new float[DS.getOutputSize()];
		float[] actOutMean = new float[DS.getOutputSize()];
		float[] outputs = new float[0];
		for(int i=0; i<DS.getEntries().size(); i++) {
			calculatedOutputs[i] = this.runReal(DS.getEntries().get(i).getInputs(), DS.getPrepared(), DS.getLogged());
			if(saveExcel) {
				if(DS.getPrepared()) {outputs = unstandardiseOutput(DS.getEntries().get(i).getOutputs());}
				else {outputs = DS.getEntries().get(i).getOutputs();}
				savedToFile[i] = new float[] {outputs[0], calculatedOutputs[i][0]};
			}
			
		}
		for(int i=0; i<calculatedOutputs.length; i++) {
			for(int j=0; j<calculatedOutputs[i].length; j++) {
				calcOutMean[j] += calculatedOutputs[i][j];
			}
		}
		for(int i=0; i<calcOutMean.length; i++) {
			calcOutMean[i] /= (float)calculatedOutputs.length;
		}
		for(int i=0; i<DS.getEntries().size(); i++) {
			if(DS.getPrepared()) {outputs = unstandardiseOutput(DS.getEntries().get(i).getOutputs());}
			else {outputs = DS.getEntries().get(i).getOutputs();}
			for(int j=0; j<DS.getOutputSize(); j++) {
				actOutMean[j] += outputs[j];
			}
		}
		for(int i=0; i<actOutMean.length; i++) {
			actOutMean[i] /= (float)DS.getEntries().size();
		}
		for(int i=0; i<calculatedOutputs.length; i++) {
			if(DS.getPrepared()) {outputs = unstandardiseOutput(DS.getEntries().get(i).getOutputs());}
			else {outputs = DS.getEntries().get(i).getOutputs();}
			for(int j=0; j<calculatedOutputs[i].length; j++) {
				RMSE[j] += Math.pow((calculatedOutputs[i][j] - outputs[j]), 2);
				MSRE[j] += Math.pow(((calculatedOutputs[i][j] - outputs[j])/outputs[j]), 2);
				CETop[j] += Math.pow((calculatedOutputs[i][j] - outputs[j]), 2);
				CEBottom[j] += Math.pow((outputs[j] - actOutMean[j]), 2);
				RSqrTop[j] += (outputs[j] - actOutMean[j])*(calculatedOutputs[i][j] - calcOutMean[j]);
				RSqrBottomLeft[j] += (float)Math.pow((outputs[j] - actOutMean[j]), 2);
				RSqrBottomRight[j] += (float)Math.pow((calculatedOutputs[i][j] - calcOutMean[j]), 2);
			}
		}
		for(int i=0; i<RMSE.length; i++) {
			RMSE[i] /= (float)DS.getEntries().size();
			RMSE[i] = (float)Math.pow(RMSE[i], 0.5);
			MSRE[i] /= (float)DS.getEntries().size();
			CE[i] = 1 - (CETop[i])/(CEBottom[i]);
			RSqr[i] = (float)Math.pow(((RSqrTop[i])/(Math.pow(RSqrBottomLeft[i]*RSqrBottomRight[i], 0.5))), 2);
		}
		if(saveExcel) {new ExcelSaver(headers, savedToFile);}
		
		return new float[][] {RMSE, MSRE, CE, RSqr};
	}
	/**Calculate the omega value for a model.
	 * @return float, value of omega of the neural network*/
	public float calcOmega() {
		if(ready) {
			float[][][] weights = this.startLayer.getWeights();
			int noWeights = 0;
			float sumWeightSquared = 0;
			for(int i=0 ;i<weights.length; i++) {
				for(int j=0; j<weights[i].length; j++) {
					for(int p=0; p<weights[i][j].length; p++) {
						sumWeightSquared += weights[i][j][p] * weights[i][j][p];
						++noWeights;
					}
				}
			}
			return sumWeightSquared / (2 * (float)noWeights);
		}
		return 0;
	}
	/**Calculates the effect each input has on the output of a neural network.
	 * @return float[], effect of each input.*/
	public float[] sumInputWeights() {
		if(this.startLayer != null) {
			return this.startLayer.sumInputWeights(this.inputSize);
		}
		return null;
	}
	/**This function is used to toggle modifications on the neural network 
	 * when training.
	 * @param modification - int, specifies which modifications to toggle.
	 * @throws IllegalArgumentException - thrown if incorrect modification 
	 * number given.*/
	public void toggleMod(int modification) throws IllegalArgumentException {
		switch(modification) {
		case(ANNEALING):
			this.annealing = !this.annealing;
			if(this.annealing && this.boldDriver) {
				this.boldDriver = !this.boldDriver;
			}
			break;
		case(BATCH):
			this.batch = !this.batch;break;
		case(BATCHMINI):
			this.batchMini = !this.batchMini;break;
		case(BOLDDRIVER):
			this.boldDriver = !this.boldDriver;
			if(this.annealing && this.boldDriver) {
				this.annealing = !this.annealing;
			}
			break;
		case(MOMENTUM):
			this.momentum = !this.momentum;break;
		case(WEIGHTDECAY):
			this.weightDecay = !this.weightDecay;break;
		default:
			throw new IllegalArgumentException("Incorrect modification number.");
		}
	}
	public float[] unstandardiseOutput(float[] outputs) {
		float[] results = new float[outputs.length];
		for(int i=0; i<results.length; i++) {
			results[i] = (((outputs[i] - 0.1f)/0.8f) * 
					(outmaxs[i] - outmins[i])) + outmins[i];
			if(this.logged) {
				results[i] = (float)Math.pow(Math.E, results[i]);
			}
		}
		return results;
	}
	/**Saves the neural network to the neuralNetwork directory.
	 * @throws IOException - Throw if file location cannot be found.*/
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
	/**Gets the name of the neural network.
	 * @return String, name of neuralNetwork.*/
	@Override
	public String getName() {return this.name;}
	/**Prints the values of the neural network.*/
	@Override
	public void printObj() {
		System.out.println("Name: "+this.name);
		System.out.println("Annealing: "+this.annealing);
		System.out.println("Batch: "+this.batch);
		System.out.println("Mini batches: "+this.batchMini);
		System.out.println("Bold Driver: "+this.boldDriver);
		System.out.println("Momentum: "+this.momentum);
		System.out.println("Weight Decay: "+this.weightDecay);
		System.out.println("Number of inputs: "+this.inputSize);
		System.out.println("Number of outputs: "+this.outputSize);
		int noHidden = (this.getNoLayers()-1);
		if(noHidden < 0) {noHidden = 0;}
		System.out.println("Number of hidden layers: "+noHidden);
	}
	/**@return float[][][], 3D array containing the weights of the neural 
	 * network.*/
	public float[][][] getWeights() {return this.startLayer.getWeights();}
	/**@return int, input size.*/
	public int getInputSize() {return this.inputSize;}
	/**@return int, number of layers in neural network.*/
	public int getNoLayers() {return this.startLayer.getNoLayers();}
	/**@param i - int, depth of layer.
	 * @return Layer, the layer of depth i.*/
	public Layer getLayerDepth(int i) {return this.startLayer.getLayerDepth(i);}
	/**Loads a neural network from the directory of FILE_PATH.
	 * @param fileName - String, the name of neuralNetwork to load.
	 * @return Object - loaded from file. 
	 * @throws ClassNotFoundException, Class of loaded object not found.
	 * @throws IOException, file not found.*/
	public static Object load(String fileName) throws IOException, ClassNotFoundException {
		// Do not include .txt in fileName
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
	/**Clones a 3D float array by values and not reference.
	 * @param oldArray - float[][][], array to clone.
	 * @return float[][][], copy of oldArray values.*/
	public static float[][][] clone(float[][][] oldArray){
		float[][][] newArray = new float[oldArray.length][][];
		for(int i=0; i<newArray.length; i++) {
			newArray[i] = new float[oldArray[i].length][];
			for(int j=0; j<newArray[i].length; j++) {
				newArray[i][j] = new float[oldArray[i][j].length];
				for(int p=0; p<newArray[i][j].length; p++) {
					newArray[i][j][p] = oldArray[i][j][p];
				}
			}
		}
		return newArray;
	}
	/**Prints a 3D float array.
	 * @param oldArray - float[][][] 3D array to print.*/
	public static void print(float[][][] oldArray){
		for(int i=0; i<oldArray.length; i++) {
			for(int j=0; j<oldArray[i].length; j++) {
				for(int p=0; p<oldArray[i][j].length; p++) {
					System.out.println(oldArray[i][j][p]);
				}
			}
		}
	}
}