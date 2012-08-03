package ga;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;


public class World {

	final static double DEATH_RATE = 0.3;
	final static int AGE_PROTECTION = 1;
	ArrayList<Entity> populationRank;
	static ArrayList<Entity> newGeneration;
	static int populationAvailable;
	static double[][] globalData;
	static double[] globalResult;
	static double[][] globalTestData;
	static double[] globalTestResult;
	static int trainingLength = 100;
	static int testLength = 0;
	static int netSize = 9;
	static int worldDeath = 0;
	static int worldBirth = 0;
	static int time = 0;
	double leadScore = 0;
	static boolean warComparison = false;
	
	public World(int initialPopulation, String filename){
		//populate global data
		this.loadData(filename);
		World.trainingLength = World.globalData.length;
		World.testLength = 0;
		
		World.newGeneration = new ArrayList<Entity>();
		for(int i=0;i<initialPopulation;i++){
			//World.newGeneration.add(new Entity());
		}
		for(int i=0;i<initialPopulation;i++){
			Entity candidate = new Entity();
			double rank = candidate.reportRank();
			System.out.println("original:"+rank);
			double temp = 1;
			double masterRank = rank;
			Entity masterCandidate = candidate;
			while(temp > .01){
				//for(int j=0; j<50; j++){
					boolean accept = false;
					Entity annealedEntity = new Entity(candidate,temp*2);
					if(annealedEntity.reportRank() > rank){
						accept = true;
						//j=0;
						temp *= 1.01;
						if(temp > 2){
							//temp = 1;
						}
					} else {
						double p = Math.exp((annealedEntity.reportRank() - rank)/(temp/16*rank));
						if(Math.random() < p){//System.out.println("p:"+p);
							accept = true;
						}
					}
					
					if(accept){
						candidate = annealedEntity;
						rank = annealedEntity.reportRank();
						if(rank > masterRank){
							masterRank = rank;
							masterCandidate = candidate;
						}
					} else {
						temp = temp*0.99;
					}
				//}
				//temp = temp*0.99;
			}
			rank = masterRank;candidate = masterCandidate;
			System.out.println("final:"+rank);
			World.newGeneration.add(candidate);
		}
		this.populationRank = new ArrayList<Entity>();
	}
	
	public void loadData(String filename){
		String homePath = "";
    	try {
			homePath = new File (".").getCanonicalPath();
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
    	ReadInput ri = new ReadInput(homePath+"/"+filename);
        World.globalData = ri.input;
        World.globalResult = ri.output;
        World.globalTestData = ri.allInput;
        World.globalTestResult = ri.allOutput;
	}
	
	public void start(){
		
		
		
		
		
		
		
		
		
		
		
		int warCount = 0;
		World.trainingLength = 100;//World.globalData.length;
		World.testLength = 0;
		for(int i=0;i<World.newGeneration.size();i++){
			World.newGeneration.get(i).rank = Double.NaN;
		}
		
		while(this.leadScore < 20000){
			//World.time++;
			//rank
			for(int i=0;i<World.newGeneration.size();i++){
				World.newGeneration.get(i).reportRank();
			}
			
			this.populationRank.addAll(World.newGeneration);
			Collections.sort(this.populationRank);
			World.newGeneration.clear();
			this.leadScore = ((Entity.NeuralNet)this.populationRank.get(0).phenotype).outputInterpretation;
			//ArrayList test = World.newGeneration;
			//breed
			
			World.populationAvailable = this.populationRank.size();
			if(this.populationRank.size() < 2000){
				World.testLength = 0;
				
				for(int i=0;i<this.populationRank.size();i++){
					if(this.populationRank.get(i).available){
						//this.populationRank.get(i).breedSelection(this.populationRank);
					}
				}
				
				//mark for death;
				int deathCount = (int) (this.populationRank.size() * World.DEATH_RATE);
				int deathIndex = this.populationRank.size() - 1;
				while(deathCount > 0){
					if(this.populationRank.get(deathIndex).age > World.AGE_PROTECTION){
						this.populationRank.get(deathIndex).alive = false;
					}
					deathIndex--;
					deathCount--;
				}
				
				//cleanup
				for(int i=0;i<this.populationRank.size();i++){
					if(this.populationRank.get(i).alive){
						this.populationRank.get(i).available = true;
					} else {
						this.populationRank.remove(i);
						i--;
						World.worldDeath++;
					}
				}
			} else {
				//world war
				World.testLength = 15;
				if(World.trainingLength + World.testLength > World.globalData.length){
					World.testLength = World.globalData.length - World.trainingLength;
					if(World.testLength < 10){
						World.testLength = 0;
					}
				}
				for(int i=0;i<this.populationRank.size();i++){
					this.populationRank.get(i).rank = Double.NaN;
				}
				Collections.sort(this.populationRank);
				
				if(this.populationRank.get(0).age > 200){
					this.populationRank.remove(0);
				}
				for(int i=1;i<this.populationRank.size();i++){
					if(this.populationRank.get(i).age > 80){
						this.populationRank.remove(i);
						i--;
					}
				}
				for(int i=0;i<this.populationRank.size()-1;i++){
					if(this.populationRank.get(i).reportRank()-this.populationRank.get(i+1).reportRank() < 0.001){
						if(this.populationRank.get(i).age < this.populationRank.get(i+1).age){
							this.populationRank.remove(i);
						}else{
							this.populationRank.remove(i+1);
						}
						i--;
					}
				}
				//first filter via profit
				for(int i=this.populationRank.size()-1;i>20;i--){
					this.populationRank.remove(i);
				}
				
				/*
				 * TODO: Not thread safe!!!!
				 */
				/*
				World.warComparison = true;
				Collections.sort(this.populationRank);
				World.warComparison = false;
				//second filter via efficiency
				for(int i=this.populationRank.size()-1;i>20;i--){
					this.populationRank.remove(i);
				}
				*/
				if(World.testLength == 0){
					for(int i=0;i<this.populationRank.size();i++){
						System.out.println("Udate rank after war:"+this.populationRank.get(i).reportRank()+" "+this.populationRank.get(i).age);
					}
					System.out.println("----------"+warCount+"--- trainingSize:"+World.trainingLength);
				}
				warCount++;
				if(this.populationRank.get(0).reportRank() < 20000){
					if(World.testLength == 0){
						World.trainingLength = 100;
					} else {
						World.trainingLength += World.testLength;
					}
					
					World.testLength = 0;
					for(int i=0;i<this.populationRank.size();i++){
						this.populationRank.get(i).rank = Double.NaN;
					}
				}
			}
		}
		//after training a few generations do a test
		//merge newGeneration
		//rank via test data
		//mark for death 80% of the population
		//update training data to include test data
		//start training again.
	}
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		World w = new World(2,"gdx.csv");
		
		w.start();
		
		Entity candidate = w.populationRank.get(0);
		System.out.println("Best score:"+candidate.reportRank()+" age:"+candidate.age+" birthday:"+candidate.birthday);
		System.out.println("Final population:"+w.populationRank.size());
		System.out.println("death:"+World.worldDeath);
		System.out.println("birth:"+World.worldBirth);
		System.out.println("done:"+World.time);
		//double deathRate = (double)World.worldDeath/((double)World.worldBirth-(double)World.newGeneration.size())*100;
		//System.out.println("Parent Death %:"+deathRate);
		try {
        	System.out.println("start result file");
        	String homePath = new File (".").getCanonicalPath();
			FileWriter fw = new FileWriter(homePath + "/trainingresult.csv",false);
			Entity.NeuralNet nnet = (Entity.NeuralNet)w.populationRank.get(0).phenotype;
			double[][] result = nnet.getRecordResult();
			for(int i=0; i < result.length; i++){
				System.out.println(result[i][1]);
				fw.write(result[i][0]+","+result[i][1]+"\n");
			}
			fw.close();
			System.out.println("Done saving result file");
        } catch (IOException e) {
        	System.out.println("error in saving result file");
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}

	public class Family {
		Entity father;
		Entity mother;
		ArrayList<Entity> children;
		double familyRank;
		int[] ancestryForChildren;
		int[] sortedAncestory;//sorted ascending, go backwards for recent entity
		
		public Family(Entity father, Entity mother){
			this.father = father;
			this.mother = mother;
			this.children = new ArrayList<Entity>();
			this.setAncestryForChildren();
			this.familyRank = this.getRank();
		}
		
		public Entity breed(){
			Entity child = this.mother.breed(this.father);
			child.family = this;
			child.ancestry = this.ancestryForChildren;
			this.children.add(child);
			return child;
		}
		
		private void setAncestryForChildren(){
			int fatherLength = Math.min(14, this.father.family.ancestryForChildren.length);
			int motherLength = Math.min(14, this.mother.family.ancestryForChildren.length);
			int arrayLength = Math.min(30, fatherLength+motherLength+2);			
			int[] ancestry = new int[arrayLength];
			ancestry[0] = this.mother.birthday;
			ancestry[1] = this.father.birthday;
			int generation = 1;
			int motherCount = 0;
			int fatherCount = 0;
			int i = 2;			
			while(i < arrayLength){
				int countForGeneration = (int) Math.pow(2,generation);
				//merge mother by generation
				if(motherCount+countForGeneration <= motherLength){
					int motherCountEnd = motherCount+countForGeneration;
					for(int j = motherCount; j<motherCountEnd; j++){
						ancestry[i] = this.mother.family.ancestryForChildren[j];
						i++;
						motherCount++;
					}
				}
				//merge father by generation
				if(fatherCount+countForGeneration <= fatherLength){
					int fatherCountEnd = fatherCount+countForGeneration;
					for(int j = fatherCount; j<fatherCountEnd; j++){
						ancestry[i] = this.father.family.ancestryForChildren[j];
						i++;
						fatherCount++;
					}
				}
				generation++;
			}
			
			this.ancestryForChildren = ancestry;
			this.sortedAncestory = Arrays.copyOf(ancestry, ancestry.length);
			Arrays.sort(this.sortedAncestory);
		}
		
		public double getRank(){
			return 0;
		}
		
		public boolean isAlive(){
			boolean alive = false;
			if(this.father.alive){
				alive = true;
			} else if(this.mother.alive){
				alive = true;
			} else {
				Iterator<Entity> i = children.iterator();
				while(i.hasNext()){
					Entity e = i.next();
					if(e.alive){
						alive = true;
						break;
					}
				}
			}
			return alive;
		}
	}
	
	public class FamilyPool {
		ArrayList<Family> families;
		public FamilyPool(){
			this.families = new ArrayList<Family>();
		}
		
		public void admitFamily(Family f){
			this.families.add(f);
		}
		
		public void removeDeadFamilies(){
			Iterator<Family> i = this.families.iterator();
			while(i.hasNext()){
				Family f = i.next();
				if(!f.isAlive()){
					f.father.family = null;
					f.mother.family = null;
					i.remove();
				}
			}
		}
	}
	
	public class DatingEntity {
		Entity entity;
		public DatingEntity(Entity e){
			this.entity = e;
			this.entity.dating = true;
		}		

		//called for younger entity(larger birthday) with older entity passed in
		public boolean hasCommonAncestry(DatingEntity e){
			boolean hasCommonAncestor = true;
			int myAncestorCount = this.entity.family.sortedAncestory.length;
			int yourAncestorCount = e.entity.family.sortedAncestory.length;
			boolean firstRun = true;
			boolean isYoursInMine = true;
			int valueToFind = 0;
			myAncestorCount--;
			yourAncestorCount--;
			
			while(true){
				if(myAncestorCount < 0 || yourAncestorCount < 0){
					hasCommonAncestor = false;
					break;
				}
				if(isYoursInMine){
					if(firstRun){
						valueToFind = e.entity.birthday;
						firstRun = false;
					} else {
						valueToFind = e.entity.family.sortedAncestory[yourAncestorCount];
					}
					while(myAncestorCount >= 0 && this.entity.family.sortedAncestory[myAncestorCount] > valueToFind){
						myAncestorCount--;
					}
					if(myAncestorCount < 0){
						hasCommonAncestor = false;
						break;
					} else if(this.entity.family.sortedAncestory[myAncestorCount] < valueToFind){
						isYoursInMine = false;
					} else {
						hasCommonAncestor = true;
						break;
					}
				} else {
					valueToFind = this.entity.family.sortedAncestory[myAncestorCount];
					while(yourAncestorCount >= 0 && e.entity.family.sortedAncestory[yourAncestorCount] > valueToFind){
						yourAncestorCount--;
					}
					if(yourAncestorCount < 0){
						hasCommonAncestor = false;
						break;
					} else if(e.entity.family.sortedAncestory[yourAncestorCount] < valueToFind){
						isYoursInMine = true;
					} else {
						hasCommonAncestor = true;
						break;
					}
				}
			}
			return hasCommonAncestor;
		}
		
		public int getAge(){
			return this.entity.age;
		}
		
		public Entity extractEntity(){
			this.entity.dating = false;
			return this.entity;
		}
	}
	
	public class DatingPool {
		ArrayList<DatingEntity> singles;
		public DatingPool() {
			this.singles = new ArrayList<DatingEntity>();
		}		
		
		public void admitEntity(Entity e){
			this.singles.add(new DatingEntity(e));
		}
		
		public void makeMatch(){
			
		}
	}
	
	public class Entity implements Comparable<Entity>{
		Genotype genes;
		Phenotype phenotype;
		int age;
		boolean available;
		double rank = Double.NaN;
		boolean alive;
		boolean dating;
		int birthday;
		Family family;
		int[] ancestry;
		
		//entity with no parents, random genetics
		public Entity(){
			this.genes = new Genotype();
			this.phenotype = new NeuralNet(this.genes);
			this.age = 0;
			this.available = true;
			this.alive = true;
			this.birthday = World.time++;
		}
		
		//new entity with genes provided via breeding
		public Entity(Genotype genes){
			this.genes = genes;
			this.phenotype = new NeuralNet(this.genes);
			this.age = 0;
			this.available = true;
			this.alive = true;
			this.birthday = World.time++;
		}
		
		//new entity based off of skewing an existing genotype
		public Entity(Entity original, double temp){
			this.genes = new Genotype(original.genes,temp);
			this.phenotype = new NeuralNet(this.genes);
			this.age = 0;
			this.available = true;
			this.alive = true;
			this.birthday = World.time++;
		}
		
		//returns for descending order
		public int compareTo(Entity e){
			int compare = 0;
			if(!World.warComparison){
				if(e.reportRank() > this.reportRank()){
					compare = 1;
				} else if(e.reportRank() < this.reportRank()){
					compare = -1;
				}
			} else {
				NeuralNet in = (NeuralNet)e.phenotype;
				NeuralNet here = (NeuralNet)this.phenotype;
				if((e.reportRank()/(double)in.swings) > (this.reportRank()/(double)here.swings)){
					compare = 1;
				} else if((e.reportRank()/(double)in.swings) < (this.reportRank()/(double)here.swings)){
					compare = -1;
				}
			}
			
			return compare;
		}
		
		public double reportRank(){
			if(Double.isNaN(this.rank)){
				this.rank = this.phenotype.getRank();
			}
			return this.rank;
		}
		/*
		public void breedSelection(ArrayList<Entity> population){
			this.available = false;
			World.populationAvailable--;//taking self out of the running
			this.age++;
			
			int childrenLimit = Math.min((int) Math.ceil(World.populationAvailable * 0.05), 10);
			int childrenCount = 0;
			while(World.populationAvailable > 0 && childrenCount < childrenLimit){
				for(int i = 0;i<population.size();i++){
					if(population.get(i).available){
						double chance = Math.random();
						if(chance > 0 && chance <= 0.1){
							population.get(i).breed(this);
							childrenCount++;
							if(childrenCount >= childrenLimit){
								break;
							}
						}
					}
				}
			}
		}*/
		
		public Entity breed(Entity mate){
			//this.available = false;
			//World.populationAvailable--;//taking self out of breeding pool
			//this.age++;
			
			Genotype newGenes = new Genotype(mate.genes, this.genes);
			Entity child = new Entity(newGenes);
			//World.newGeneration.add(child);
			//World.worldBirth++;
			return child;
		}
		
		
		public class Genotype {
			//arrays representing multiple chromosomes
			ArrayList<ArrayList<Double>> father;
			ArrayList<ArrayList<Double>> mother;
			
			//initial genetics from no parents
			public Genotype(){
				this.father = new ArrayList<ArrayList<Double>>();
				this.mother = new ArrayList<ArrayList<Double>>();
				int wtCount = World.netSize + World.globalData[0].length + 1;
				for(int i=0; i<World.netSize; i++){
					ArrayList<Double> tempFather = new ArrayList<Double>();
					ArrayList<Double> tempMother = new ArrayList<Double>();
					for(int j=0; j<wtCount; j++){
						tempFather.add(Math.random()*2-1);
						tempMother.add(Math.random()*2-1);
					}
					this.father.add(tempFather);
					this.mother.add(tempMother);
				}
			}
			
			//produce new offspring genetics
			public Genotype(Genotype father, Genotype mother){
				this.father = this.splice(father.father, father.mother);
				this.mother = this.splice(mother.father, mother.mother);
			}
			
			//annealing
			public Genotype(Genotype original, double temperature){
				this.father = new ArrayList<ArrayList<Double>>();
				this.mother = new ArrayList<ArrayList<Double>>();
				for(int i=0; i<original.father.size(); i++){
					ArrayList<Double> tempFather = new ArrayList<Double>();
					ArrayList<Double> tempMother = new ArrayList<Double>();
					for(int j=0; j<original.father.get(i).size(); j++){
						tempFather.add(original.father.get(i).get(j) + (Math.random()*temperature*2 - temperature));
						tempMother.add(original.mother.get(i).get(j) + (Math.random()*temperature*2 - temperature));
					}
					this.father.add(tempFather);
					this.mother.add(tempMother);
				}
			}
			
			//gene splicing
			private ArrayList<ArrayList<Double>> splice(ArrayList<ArrayList<Double>> father, ArrayList<ArrayList<Double>> mother){
				ArrayList<ArrayList<Double>> child = new ArrayList<ArrayList<Double>>();
				int chromosomeCount = father.size();
				for(int i=0; i<chromosomeCount; i++){
					ArrayList<Double> newChromosome = new ArrayList<Double>();
					int geneCount = father.get(i).size();
					double centriole = (Math.random()*2-1)*geneCount;
					int junction = Math.abs((int)centriole);
					if(centriole < 0){
						//mother goes first
						for(int j=0;j<junction;j++){
							newChromosome.add(new Double(mother.get(i).get(j).doubleValue()));
						}
						for(int j=junction;j<geneCount;j++){
							newChromosome.add(new Double(father.get(i).get(j).doubleValue()));
						}
					} else {
						//father goes first
						for(int j=0;j<junction;j++){
							newChromosome.add(new Double(father.get(i).get(j).doubleValue()));
						}
						for(int j=junction;j<geneCount;j++){
							newChromosome.add(new Double(mother.get(i).get(j).doubleValue()));
						}
					}
					//mutate
					Double junctionValue = newChromosome.get(junction);
					junctionValue += junctionValue * (Math.random()*0.4-0.2);
					if(junctionValue > 10.0){
						junctionValue = 10.0;
					} else if(junctionValue < -10.0){
						junctionValue = -10.0;
					}
					newChromosome.set(junction, junctionValue);
					child.add(newChromosome);
				}
				
				return child;
			}
			
		}
		
		public class NeuralNet implements Phenotype {
			ArrayList<Node> nodeList;
			int pattern;//current pattern number input nodes are pointing to in dataSet
			double outputInterpretation;
			int trades;//amount of total buys and sells
			int swings;//amount of times the action switches from buy to sell and vice versa
			boolean record = false;//end node to reference to start recording
			private double[][] recordResult;
			private double[][] dataSet;//local so data can be switched at will with World collections
			private double[] resultSet;
			int trainingLength;//number of patterns to train with
			int testLength;//number of patterns to test with
			boolean inTest;
			
			public NeuralNet(Genotype genes){
				this.nodeList = new ArrayList<Node>();
				
				//add inputs
				for(int i=0; i<World.globalData[0].length; i++){
					this.nodeList.add(new InputNode(this, i));
				}
				
				//add hidden
				for(int i=0; i<genes.father.size()-1; i++){
					this.nodeList.add(new HiddenNode(this, genes.father.get(i),genes.mother.get(i)));
				}
				//add output
				int lastNode = genes.father.size()-1;
				this.nodeList.add(new OutputNode(this, genes.father.get(lastNode),genes.mother.get(lastNode)));
			}
			
			public double getRank(){
				this.dataSet = World.globalData;
				this.resultSet = World.globalResult;
				this.trainingLength = World.trainingLength;
				this.testLength = World.testLength;
				
				this.outputInterpretation = 0;
				this.trades = 0;
				this.swings = 1;
				this.run();
				//System.out.println("Interpret output here:"+this.outputInterpretation);
				if(this.trades == 0){
					return 0;
				} else {
					return this.outputInterpretation;
				}
			}
			
			public double[][] getRecordResult(){
				this.dataSet = World.globalTestData;
				this.resultSet = World.globalTestResult;
				this.trainingLength = this.dataSet.length;
				this.testLength = 0;
				
				this.outputInterpretation = 0;
				this.trades = 0;
				this.swings = 1;
				this.record = true;
				this.recordResult = new double[this.resultSet.length][2];
				this.run();
				this.record = false;
				return this.recordResult;
			}
			
			public void run(){
				this.inTest = false;
				
				for(int i=0; i<this.nodeList.size(); i++){
					this.nodeList.get(i).output = 0;
					this.nodeList.get(i).avg = 0;
					this.nodeList.get(i).dev = 1;
				}
				for(int i=0;i<7;i++){
					this.pattern = i;
					for(int j=0;j<this.nodeList.size();j++){
						this.nodeList.get(j).feedforward();
					}
				}
				for(int i=0; i<this.nodeList.size(); i++){
					this.nodeList.get(i).output = 0;
				}
				
				for(int i=0;i<(this.trainingLength + this.testLength);i++){
					this.pattern = i;
					if(i >= this.trainingLength){
						this.inTest = true;
					}
					for(int j=0;j<this.nodeList.size();j++){
						this.nodeList.get(j).feedforward();
					}
				}
			}
			
			public class InputNode extends Node{
				int order;
				NeuralNet nnet;
				
				public InputNode(NeuralNet n, int order){
					this.nnet = n;
					this.order = order;
				}
				
				public void feedforward(){
					double result = this.nnet.dataSet[this.nnet.pattern][this.order];
					this.output = this.standardize(result);
				}
			}

			public class HiddenNode extends Node{
				NeuralNet nnet;
				double[] wts;
				
				public HiddenNode(NeuralNet n, ArrayList<Double> father, ArrayList<Double> mother){
					this.nnet = n;
					wts = new double[father.size()];
					for(int i=0; i<father.size(); i++){
						wts[i] = father.get(i)+mother.get(i);
					}
				}
				
				public void feedforward(){
					double sum = this.wts[0];
					for(int i=0; i<this.nnet.nodeList.size(); i++){
						sum += this.wts[i+1] * this.nnet.nodeList.get(i).getOutput();
					}
					double result = Math.tanh(sum);
					this.output = this.standardize(result);
				}
			}
			
			public class OutputNode extends Node{
				NeuralNet nnet;
				double[] wts;
				double cashAmount=10000;
				double stockAmount=0;
				int lastTradeDirection = 0;
				double testInterpretation = 0;
				
				public OutputNode(NeuralNet n, ArrayList<Double> father, ArrayList<Double> mother){
					this.nnet = n;
					wts = new double[father.size()];
					for(int i=0; i<father.size(); i++){
						wts[i] = father.get(i)+mother.get(i);
					}
				}
				
				public void feedforward(){
					if(this.nnet.pattern == 0){
						this.cashAmount = 10000;
						this.stockAmount = 0;
						this.lastTradeDirection = 0;
						this.testInterpretation = 0;
					}
					if(this.nnet.inTest && this.testInterpretation == 0){
						this.testInterpretation = this.nnet.outputInterpretation;
					}
					
					double sum = this.wts[0];
					for(int i=0; i<this.nnet.nodeList.size(); i++){
						sum += this.wts[i+1] * this.nnet.nodeList.get(i).getOutput();
					}
					this.output = this.standardize(sum);
					
					double stockPrice = this.nnet.resultSet[this.nnet.pattern];
					int action=(int) Math.round(sum);
					if(action >= 1){
						//buy
						if(this.cashAmount > 0){
							int maxSharesToBuy = (int)((this.cashAmount-5)/stockPrice);
							if(maxSharesToBuy < 0){
								maxSharesToBuy = 0;
							}
							if(maxSharesToBuy < action){
								action = maxSharesToBuy;
							}
							this.stockAmount += (double)action;
							this.cashAmount -= (((double)action * stockPrice)+5);
							this.nnet.trades++;
							if(this.lastTradeDirection == -1){
								this.lastTradeDirection = 1;
								this.nnet.swings++;
							}
						} else {
							this.lastTradeDirection = 0;
							action = 0;
						}
					} else if (action <= -1){
						//sell
						action = Math.abs(action);
						if(this.stockAmount > 0){
							if(this.stockAmount < action){
								action = (int)this.stockAmount;
							}
							this.cashAmount += (action * stockPrice) - 5;
							this.stockAmount -= action;
							this.nnet.trades++;
							if(this.lastTradeDirection == 1){
								this.lastTradeDirection = -1;
								this.nnet.swings++;
							}
							action *= -1;//for record keeping
						} else {
							this.lastTradeDirection = 0;
							action = 0;
						}
					}
					
					if(this.nnet.inTest){
						this.nnet.outputInterpretation = this.cashAmount + this.stockAmount * stockPrice - this.testInterpretation;
					} else {
						this.nnet.outputInterpretation = this.cashAmount + this.stockAmount * stockPrice;
					}

					if(this.nnet.record){
						this.nnet.recordResult[this.nnet.pattern][0] = stockPrice;
						this.nnet.recordResult[this.nnet.pattern][1] = action;
					}
				}
			}
			
			public abstract class Node{
				public double avg;
				public double dev;
				public double output;
				
				public double getOutput(){
					return this.output;
				}
				public abstract void feedforward();
				public double standardize(double result){
					this.avg = result*0.3+this.avg*0.7;
					this.dev = Math.abs(result-this.avg)*0.3+this.dev*0.7;
					return (result-this.avg)/this.dev;
				}
			}
		}

	}
	
	public interface Phenotype {
		public double getRank();
	}
	
}