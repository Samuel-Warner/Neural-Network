package general;

// Built-in libraries
import java.util.Scanner;
import java.io.IOException;
import java.time.LocalTime;

// Custom classes
import dataProcessing.DataSet;
import dataProcessing.ExcelLoader;
import neuralNetwork.Layer;
import neuralNetwork.NeuralNetwork;

/**Class used to interact with classes in the program.
 * @author F225835*/
public class UI {
	private static Object hand;
	/**Creates objects such as NeuralNetwork, DataSet, or ExcelLoader which 
	 * are assigned to hand.
	 * @param args - String[], arguments for method.
	 * @throws IllegalArgumentException, incorrect number of arguments or 
	 * object type.*/
	private static void create(String[] args) throws IllegalArgumentException{
		String type = args[1];
		switch(type) {
		case"NN":
			if(args.length == 4) {
				String name = args[2];
				int inputSize = Integer.parseInt(args[3]);
				hand = new NeuralNetwork(name, inputSize);
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for creating neural network.");
			}
			break;
		case"DS":
			if(args.length == 5) {
				String name = args[2];
				int inputSize = Integer.parseInt(args[3]);
				int outputSize = Integer.parseInt(args[4]);
				hand = new DataSet(name, inputSize, outputSize);
				break;
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for creating data set.");
			}
		case"EL":
			if(args.length == 3) {
				String name = args[2];
				hand = new ExcelLoader(name);
				break;
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for creating ExcelLoader.");
			}
		default:
			throw new IllegalArgumentException("Incorrect object type.");
		}		
	}
	private static void addLayer(String[] args) throws Exception {
		if(hand != null && hand instanceof NeuralNetwork) {
			if(args.length == 2) {
				int size = Integer.parseInt(args[1]);
				((NeuralNetwork)hand).addLayer(new Layer(size));;
			}else {
				throw new Exception("Incorrect number of parameters for " +
						"adding a layer.");
			}
		}else {
			throw new Exception("Neural network must be created or selected.");
		}
	}
	/**Static method which prepares the object in the hand which does various 
	 * things depending on the class of the object in hand.
	 * @throws IllegalStateException, item in hand not prepareable.
	 * @throws Exception, from called methods.*/
	private static void prepare(String[] args) throws IllegalStateException,Exception {
		if(hand instanceof NeuralNetwork) {
			((NeuralNetwork)hand).prepare();
		}else if(hand instanceof DataSet){
			((DataSet)hand).standardize();
		}else if(hand instanceof ExcelLoader){
			hand = ((ExcelLoader)hand).load();
		}else {
			throw new IllegalStateException("Selected item is not prepareable.");
		}
	}
	/***/
	private static void applyLogTrans(String[] args) throws IllegalStateException {
		if(hand instanceof DataSet){
			((DataSet)hand).logTransform();
		}else {
			throw new IllegalStateException("Hand must contani DataSet.");
		}
	}
	/**Static method which will run an input on a NeuralNetwork object in hand.
	 * @param args - String[], arguments including inputs.
	 * @throws IllegalStateException, hand does not have a NeuralNetwork object.
	 * @throws IllegalArgumentException, incorrect number of arguments.
	 * @throws Exception, from called methods.*/
	private static void run(String[] args) 
			throws IllegalStateException,IllegalStateException,Exception {
		if(hand instanceof NeuralNetwork) {
			if(args.length == 2) {
				String[] strInput = args[1].split(",");
				float[] input = new float[strInput.length];
				for(int i=0;i<input.length;i++) {
					input[i] = Float.parseFloat(strInput[i].trim());
				}
				float[] output = ((NeuralNetwork)hand).runReal(input, false, false);
				for(int i=0;i<output.length;i++) {
					System.out.print(output[i]);
					if(i != output.length - 1) {
						System.out.print(", ");
					}
				}
				System.out.println("");
			}else {
				throw new IllegalArgumentException("Incorrect number of parameters for running.");
			}
		}else {
			throw new IllegalStateException("Neural network must be selected to run.");
		}
	}
	/**Trains the neural network on DataSets and various arguments.
	 * @param args - String[], arguments to train neural network.
	 * @throws IllegalArgumentException, incorrect number of arguments.
	 * @throws IllegalStateException, hand does not contain NeuralNetwork.
	 * @throws Exception, from called methods.*/
	private static void train(String[] args) 
			throws IllegalArgumentException,IllegalStateException,Exception {
		if(hand instanceof NeuralNetwork) {
			if(args.length == 6) {
				DataSet DS = (DataSet)DataSet.load(args[1]);
				DataSet valSet = (DataSet)DataSet.load(args[2]);
				float learningParam = Float.parseFloat(args[3]);
				int iterations = Integer.parseInt(args[4]);
				boolean saveExcel = Boolean.parseBoolean(args[5]);
				LocalTime start = LocalTime.now();
				((NeuralNetwork)hand).train(DS, valSet, learningParam, 
						iterations, saveExcel);
				LocalTime end = LocalTime.now();
				System.out.println("Time take : "+((end.toNanoOfDay() - 
						start.toNanoOfDay())/1000000000)+" Seconds");
			}else if(args.length == 11) {
				DataSet DS = (DataSet)DataSet.load(args[1]);
				DataSet valSet = (DataSet)DataSet.load(args[2]);
				float learningParam = Float.parseFloat(args[3]);
				int iterations = Integer.parseInt(args[4]);
				float maxLP = Float.parseFloat(args[5]);
				float minLP = Float.parseFloat(args[6]);
				float endLP = Float.parseFloat(args[7]);
				int miniBatchSize = Integer.parseInt(args[8]);
				int validationIterations = Integer.parseInt(args[9]);
				boolean saveExcel = Boolean.parseBoolean(args[10]);
				LocalTime start = LocalTime.now();
				((NeuralNetwork)hand).train(DS, valSet, learningParam, 
						iterations, maxLP, minLP, endLP, 
						miniBatchSize, validationIterations, saveExcel
				);
				LocalTime end = LocalTime.now();
				System.out.println("Time take : "+((end.toNanoOfDay() - 
						start.toNanoOfDay())/1000000000)+" Seconds");
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for training.");
			}
			
		}else {
			throw new IllegalStateException("Neural network must be " +
					"selected to run.");
		}
	}
	/**Adds an entry to DataSet or input column to excelLoader.
	 * @param args - String[], arguments for method.
	 * @throws IllegalArgumentException, incorrect number of arguments.
	 * @throws IllegalStateException, hand not DataSet or ExcelLoader.
	 * @throws Exception, from called methods*/
	private static void addEntry(String[] args) 
			throws IllegalArgumentException,IllegalStateException,Exception {
		if(hand instanceof DataSet) {
			if(args.length == 3) {
				String[] strInput = args[1].split(",");
				float[] input = new float[strInput.length];
				for(int i=0;i<input.length;i++) {
					input[i] = Float.parseFloat(strInput[i].trim());
				}
				String[] strOutput = args[2].split(",");
				float[] output = new float[strOutput.length];
				for(int i=0;i<output.length;i++) {
					output[i] = Float.parseFloat(strOutput[i].trim());
				}
				((DataSet)hand).addEntry(input, output);
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for running.");
			}
		}else if(hand instanceof ExcelLoader){
			if(args.length == 3) {
				String name = args[1];
				int xpos = Integer.parseInt(args[2]);
				((ExcelLoader)hand).addInputColumn(name, xpos);
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for running.");
			}
		}else {
			throw new IllegalStateException("Hand must be DataSet or " +
					"ExcelLoader.");
		}
	}
	/**Adds an output column to ExcelLoader object.
	 * @param args - String[], arguments for method.
	 * @throws IllegalArgumentException, if incorrect number of parameters.
	 * @throws IllegalStateException, if hand not ExcelLoader.*/
	private static void addOutput(String[] args) throws IllegalArgumentException, IllegalStateException{
		if(hand instanceof ExcelLoader){
			if(args.length == 3) {
				String name = args[1];
				int xpos = Integer.parseInt(args[2]);
				((ExcelLoader)hand).addOutputColumn(name, xpos);
			}else {
				throw new IllegalArgumentException("Incorrect number of parameters for running.");
			}
		}else {
			throw new IllegalStateException("Excel loader must be selected to run.");
		}
	}
	/**Saves a saveable object to file.
	 * @param args - String[], empty.
	 * @throws IllegalStateException, hand not saveable.
	 * @throws IOException, from called classes.*/
	private static void save(String[] args) throws IllegalStateException, IOException {
		if(Saveable.class.isAssignableFrom(hand.getClass())){
			((Saveable)hand).save();
		}else {
			throw new IllegalStateException("Object is not saveable.");
		}
	}
	/**Prints a printable object.
	 * @param args - String[], empty.
	 * @throws IllegalStateException, Object in hand not printable.*/
	private static void print(String[] args) throws IllegalStateException {
		if(Printable.class.isAssignableFrom(hand.getClass())){
			((Printable)hand).printObj();
		}else {
			throw new IllegalStateException("Object is not printable.");
		}
	}
	/**Loads an object from a file.
	 * @param args - String[], contains type and name.
	 * @throws IllegalStateException, object in hand not loadable.
	 * @throws IOException, from called methods.
	 * @throws ClassNotFoundException, from called methods. */
	private static void load(String[] args) 
			throws IllegalStateException,IllegalArgumentException, ClassNotFoundException, IOException {
		if(args.length == 3) {
			String type = args[1];
			String name = args[2];
			if(type.equals("DS")) {
				hand = DataSet.load(name);
			}else if(type.equals("NN")) {
				hand = NeuralNetwork.load(name);
			}else {
				throw new IllegalStateException("Incorrect object type.");
			}
		}else {
			throw new IllegalArgumentException("Incorrect number of parameters" +
					" for running.");
		}
	}
	/**Sets the input headers a DataSet.
	 * @param args - String[], arguments holds input headers.
	 * @throws IllegalArgumentException, incorrect number of parameters.
	 * @throws IllegalStateException, DataSet not in hand.*/
	private static void setInputHeaders(String[] args) 
			throws IllegalArgumentException, IllegalStateException {
		if(hand instanceof DataSet) {
			if(args.length == 2) {
				((DataSet)hand).setInputHeaders(args[1].split(","));
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for setting input headers.");
			}
		}else {
			throw new IllegalStateException("Hand is not DataSet.");
		}
	}
	/**Sets the output headers a DataSet.
	 * @param args - String[], arguments holds output headers.
	 * @throws IllegalArgumentException, incorrect number of parameters.
	 * @throws IllegalStateException, DataSet not in hand.*/
	private static void setOutputHeaders(String[] args) throws IllegalArgumentException,IllegalStateException {
		if(hand instanceof DataSet) {
			if(args.length == 2) {
				((DataSet)hand).setOutputHeaders(args[1].split(","));
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for setting input headers.");
			}
		}else {
			throw new IllegalStateException("Hand is not DataSet.");
		}
	}
	/**Sorts DataSet entries by a given header.
	 * @param args - String[], contains header to sort by.
	 * @throws IllegalArgumentException, incorrect number of parameters.
	 * @throws IllegalStateException, DataSet not in hand.*/
	private static void sortDS(String[] args) 
			throws IllegalArgumentException,IllegalStateException {
		if(hand instanceof DataSet) {
			if(args.length == 2) {
				((DataSet)hand).sort(args[1]);
			}else {
				throw new IllegalArgumentException("Incorrect number of parameters for setting input headers.");
			}
		}else {
			throw new IllegalStateException("Hand is not DataSet.");
		}
	}
	/**Removes outliers from DataSet in hand.
	 * @param args - String[], arguments not required.
	 * @throws IllegalStateException, DataSet not in hand.
	 * @throws IllegalArgumentException, if incorrect remove type given.*/
	private static void remove(String[] args) throws IllegalStateException,IllegalArgumentException {
		if(hand instanceof DataSet) {
			switch(args[1]) {
			case"0":
				((DataSet)hand).removeOutliers();
			case"1":
				((DataSet)hand).removeErroneous();
				break;
			default:
				throw new IllegalArgumentException("Inccorect remove type.");
			}
			
		}
		else {throw new IllegalStateException("Hand is not DataSet.");}
	}
	/**Calculates and prints measure of a neural network performance of a 
	 * NeuralNetwork in hand.
	 * @param args - String[], arguments contains name of test DataSet.
	 * @throws IllegalArgumentException, incorrect number of arguments.
	 * @throws IllegalStateException, NeuralNetwork not in hand.
	 * @throws Exception, from called methods.
	 * @throws IOException, from called methods.
	 * @throws ClassNotFoundException, from called methods.*/
	private static void calculateError(String[] args) 
			throws IllegalArgumentException, IllegalStateException, 
			ClassNotFoundException, IOException, Exception {
		if(hand instanceof NeuralNetwork) {
			if(args.length == 3) {
				boolean saveExcel = Boolean.parseBoolean(args[2]);
				float[][] errors = ((NeuralNetwork)hand).calcError((DataSet)DataSet.load(args[1]), saveExcel);
				String[] errorTypes = new String[] {
					"Root Mean Squared Error", 
					"Mean Squared Relative Error", 
					"Coefficient of Efficiency", 
					"R-Squared (Coefficient of Determination)"
				};
				for(int i=0; i<errors.length; i++) {
					System.out.println(errorTypes[i]);
					for(int j=0; j<errors[i].length; j++) {
						System.out.print(errors[i][j]);
						if(j != errors[i].length-1) {
							System.out.print(", ");
						}
					}
					System.out.println("");
				}
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for calculating error.");
			}
		}else {
			throw new IllegalStateException("Hand is not NeuralNetwork.");
		}
	}
	/**Splits a DataSet into a number of new DataSets with the same entries.
	 * @param args - String[], arguments contains names and ratio.
	 * @throws IllegalArgumentException, incorrect number of parameters.
	 * @throws IllegalStateExcpetion, DataSet not in hand.
	 * @throws IOException, from called methods.*/
	private static void split(String[] args) 
			throws IllegalArgumentException, IllegalStateException, IOException {
		if(hand instanceof DataSet) {
			if(args.length == 3) {
				String[] names = args[1].split(",");
				String[] strRatio = args[2].split(",");
				int[] ratio = new int[strRatio.length];
				for(int i=0; i<ratio.length; i++) {
					ratio[i] = Integer.parseInt(strRatio[i]);
				}
				((DataSet)hand).split(names, ratio);
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters for calculating error.");
			}
		}else {
			throw new IllegalStateException("Hand is not NeuralNetwork.");
		}
	}
	/**Calculates and displays skew of all fields in a neural network.
	 * @param args - String[], arguments, empty.
	 * @throws IllegalStateException, incorrect number of arguments.*/
	private static void displaySkew(String[] args) throws IllegalStateException {
		if(hand instanceof DataSet) {
			float mean = 0;
			for(int i=0; i<((DataSet)hand).getInputSize() + 
					((DataSet)hand).getOutputSize(); i++) {
				float value = ((DataSet)hand).calcSkew(i);
				mean += value;
				System.out.println(value);
			}
			mean /= ((DataSet)hand).getInputSize();
			System.out.println("Mean: "+mean);
				
		}else {
			throw new IllegalStateException("Hand is not NeuralNetwork.");
		}
	}
	/**Gets the data about the output of a DataSet.
	 * @param args - String[], arguments empty.
	 * @throws IllegalStateException, if hand does not contain DataSet.*/
	private static void getData(String[] args) throws IllegalStateException {
		if(hand instanceof DataSet) {
			float[][] data = ((DataSet)hand).getData();
			String[] errorTypes = new String[] {
				"Mean", 
				"Standard Deviation", 
				"Min", 
				"Max"
			};
			for(int i=0; i<data.length; i++) {
				System.out.println(errorTypes[i]);
				for(int j=0; j<data[i].length; j++) {
					System.out.print(data[i][j]);
					if(j != data[i].length-1) {
						System.out.print(", ");
					}
				}
				System.out.println("");
			}
		}else {
			throw new IllegalStateException("Hand is not DataSet.");
		}
	}
	/**Calculates and prints the effect of every input on the output of a 
	 * neural network.
	 * @param args - String[], arguments empty.
	 * @throws IllegalStateException, hand is not a NeuralNetwork.*/
	private static void sumWeights(String[] args) throws IllegalStateException{
		if(hand instanceof NeuralNetwork) {
			float[] data = ((NeuralNetwork)hand).sumInputWeights();
			for(int i=0; i<data.length; i++) {System.out.println(data[i]);}
		}else {
			throw new IllegalStateException("Hand is not NeuralNetwork.");
		}
	}
	/**Toggles the modifications of a NeuralNetwork object.
	 * @param args - String[], arguments contains modification to toggle.
	 * @throws IllegalArgumentException, incorrect number of arguments.
	 * @throws IllegalStateException, if hand does not contain NeuralNetwork.*/
	private static void changeModi(String[] args) 
			throws IllegalArgumentException, IllegalStateException {
		if(hand instanceof NeuralNetwork) {
			if(args.length == 2) {
				int selection = -1;
				switch(args[1]) {
				case"ANN":
					selection = NeuralNetwork.ANNEALING;break;
				case"BATCH":
					selection = NeuralNetwork.BATCH;break;
				case"BATMINI":
					selection = NeuralNetwork.BATCHMINI;break;
				case"BOLD":
					selection = NeuralNetwork.BOLDDRIVER;break;
				case"MOM":
					selection = NeuralNetwork.MOMENTUM;break;
				case"DECAY":
					selection = NeuralNetwork.WEIGHTDECAY;break;
				}
				((NeuralNetwork)hand).toggleMod(selection);
			}else {
				throw new IllegalArgumentException("Incorrect number of " +
						"parameters.");
			}
		}else {
			throw new IllegalStateException("Hand is not NeuralNetwork.");
		}
	}
	/**Prints the list of possible commands.
	 * @param args - String[], empty.*/
	private static void printCommands(String[] args) {
		System.out.println("CRT\nSyntax: CRT type name inputSize " +
				"learningFactor/outputSize;");
		System.out.println("ADDL\nSyntax: ADDL size Activation;");
		System.out.println("ADDE\nSyntax: ADDE inputs outputs;");
		System.out.println("ADDO\nSyntax: ADDO columnName columnPosition;");
		System.out.println("PRE\nSyntax: PRE;");
		System.out.println("LOG\nSyntax: LOG;");
		System.out.println("RUN\nSyntax: RUN input;");
		System.out.println("TRAIN\nSyntax: TRAIN TrainingSet ValSet "
				+ "learningParameter numberOfEpoch save; or TRAIN TrainingSet "
				+ "ValSet learningParameter numberOfEpoch maxLearningParameter "
				+ "minLearningParameter endLearningParameter batchSize "
				+ "validationIterations save;");
		System.out.println("SAVE\nSyntax: SAVE;");
		System.out.println("PRINT\nSyntax: PRINT;");
		System.out.println("LOAD\nSyntax: LOAD type name;");
		System.out.println("SETIN\nSyntax: SETIN inputNames;");
		System.out.println("SETIN\nSyntax: SETOUT outputNames;");
		System.out.println("SORT\nSyntax: SORT columnName;");
		System.out.println("RMV\nSyntax: RMV type;");
		System.out.println("CALCERR\nSyntax: CALCERR TestSet save;");
		System.out.println("SKEW\nSyntax: SKEW;");
		System.out.println("SPLIT\nSyntax: SPLIT DataSetNames Ratio;");
		System.out.println("DATA\nSyntax: DATA;");
		System.out.println("SUM\nSyntax: SUM;");
		System.out.println("TOGGLE\nSyntax: TOGGLE ModName;");
		System.out.println("COMMANDS\nSyntax: COMMANDS;");
	}
	/**Method that processes a string input given by a user.
	 * @param inputString - String, command from user.
	 * @throws Exception, various from other methods.*/
	private static void processInput(String inputString) throws Exception{
		inputString = inputString.substring(0, inputString.length()-1);
		String[] args = inputString.split(" ");
		if(args.length > 0) {
			switch(args[0]) {
			case "CRT":
				create(args);break;
			case "ADDL":
				addLayer(args);break;
			case "ADDE":
				addEntry(args);break;
			case "ADDO":
				addOutput(args);break;
			case "PRE":
				prepare(args);break;
			case "LOG":
				applyLogTrans(args);break;
			case "RUN":
				run(args);break;
			case "TRAIN":
				train(args);break;
			case "SAVE":
				save(args);break;
			case "PRINT":
				print(args);break;
			case "LOAD":
				load(args);break;
			case "SETIN":
				setInputHeaders(args);break;
			case "SETOUT":
				setOutputHeaders(args);break;
			case "SORT":
				sortDS(args);break;
			case "RMV":
				remove(args);break;
			case "CALCERR":
				calculateError(args);break;
			case "SKEW":
				displaySkew(args);break;
			case "SPLIT":
				split(args);break;
			case "DATA":
				getData(args);break;
			case "SUM":
				sumWeights(args);break;
			case "TOGGLE":
				changeModi(args);break;
			case "COMMANDS":
				printCommands(args);break;
			default:
				throw new Exception("Unknown command.");
			}
		}
	}
	/**Method that is used to get inputs from a user.*/
	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		String input = "";
		try {
			processInput("LOAD NN ModVar;");
			processInput("TRAIN TrainSetLog ValSetLog 0.45 10000 0.75 0.01 0.01 60 2000 false;");
			processInput("CALCERR ValSetLog false;");
		}catch(Exception e) {
			e.printStackTrace();
		}
		while(true) {
			if(hand != null) {
				if(Nameable.class.isAssignableFrom(hand.getClass())){
					System.out.print(((Nameable)hand).getName());
				}
			}
			System.out.print(">");
			input += scanner.nextLine();
			if(input.contains(";")) {
				if(input.equals("exit;")) {
					break;
				}
				try {
					processInput(input);
				}catch(Exception e) {
					e.printStackTrace();
				}
				
				input = "";
			}
		}
		scanner.close();
	}
}
