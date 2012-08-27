package ga;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;


public class World {

	//final static double DEATH_RATE = 0.3;
	//final static int AGE_PROTECTION = 1;
	//ArrayList<Entity> populationRank;
	//static ArrayList<Entity> newGeneration;
	//static int populationAvailable;
	static double[][] globalData;//set in loadData function
	static double[][] globalResult;//set in loadData function
	static double[][] globalTestData;//set in loadData function
	static double[][] globalTestResult;//set in loadData function
	static int outputLength;//set in loadData function
	static double[][] dataSet;//training/test data assigned at will so all entities are in sync
	static double[][] resultSet;//ditto
	//static int trainingLength = 100;//not used yet
	//static int testLength = 0;//not used yet
	static int netSize = 15;//hidden node count; output count added on when file is read and user defines output count
	//static int worldDeath = 0;
	//static int worldBirth = 0;
	static int time = 0;//time in birth number, each birth increments time
	double leadScore = 0;
	static boolean warComparison = false;
	static int maxFamilyPoolSize = 800;
	
	DatingPool datingPool;
	FamilyPool familyPool;
	
	public World(int initialPopulation, String filename){
		this.familyPool = new FamilyPool();
		this.datingPool = new DatingPool();
		Family firstFamily = new Family();
		
		//populate global data
		this.loadData(filename);
		World.netSize += World.outputLength;
		World.dataSet = World.globalData;
		World.resultSet = World.globalResult;
		//World.trainingLength = World.dataSet.length;//keep, not used yet
		//World.testLength = 0;//keep, not used yet
		
		for(int i=0;i<initialPopulation;i++){
			Entity candidate = new Entity();
			double rank = candidate.getRank();
			System.out.println("original:"+rank);
			double temp = 1;
			double masterRank = rank;
			Entity masterCandidate = candidate;
			while(temp > .01){
				//for(int j=0; j<50; j++){
					boolean accept = false;
					Entity annealedEntity = new Entity(candidate,temp*2);
					if(annealedEntity.getRank() > rank){
						accept = true;
						//j=0;
						//temp *= 1.01;
						if(temp > 2){
							//temp = 1;
						}
					} else {
						double p = Math.exp((annealedEntity.getRank() - rank)/(temp/16*rank));
						if(Math.random() < p){//System.out.println("p:"+p);
							accept = true;
						}
					}
					
					if(accept){
						candidate = annealedEntity;
						rank = annealedEntity.getRank();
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
			//World.newGeneration.add(candidate);
			firstFamily.adopt(masterCandidate);
			this.datingPool.admitEntity(masterCandidate);
			
		}
		//this.populationRank = new ArrayList<Entity>();
		this.datingPool.addToFamilyPool(this.familyPool);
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
        World.outputLength = ri.outputLength;
	}
	
	public void start(){
		int count = 0;
		while(count < 400){
			if(count % 100 == 0){
				Collections.sort(this.familyPool.families);
				Family adamAndEve = this.familyPool.families.get(0);
				adamAndEve.father.alive = true;
				adamAndEve.mother.alive = true;
				adamAndEve.father.family.father = null;
				adamAndEve.father.family.mother = null;
				adamAndEve.father.family.children.clear();
				adamAndEve.mother.family.father = null;
				adamAndEve.mother.family.mother = null;
				adamAndEve.mother.family.children.clear();
				adamAndEve.children.clear();
				this.familyPool.families.clear();
				this.familyPool.families.add(adamAndEve);
				this.datingPool.singles.clear();
			}
			this.familyPool.addToDatingPool(this.datingPool);
			
			this.datingPool.addToFamilyPool(this.familyPool);
			count++;
			System.out.println(count+":familysize="+this.familyPool.families.size()+":datingsize="+this.datingPool.singles.size());
		}
		
		Collections.sort(this.familyPool.families);		
	}
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		World w = new World(2,"gdx.csv");
		
		w.start();
		Family topFamily = w.familyPool.families.get(0);
		System.out.println("Top training score:"+topFamily.getRank());
		System.out.println("Father training score:"+topFamily.father.getRank());
		System.out.println("Mother training score:"+topFamily.mother.getRank());
		//throw in test data
		topFamily.deleteRank();
		topFamily.deleteOutputResult();
		topFamily.father.deleteRank();
		topFamily.father.nnet.deleteOutputResult();
		topFamily.mother.deleteRank();
		topFamily.mother.nnet.deleteOutputResult();
		World.dataSet = World.globalTestData;
		World.resultSet = World.globalTestResult;
		System.out.println("Top test score:"+topFamily.getRank());
		System.out.println("Father test score:"+topFamily.father.getRank());
		System.out.println("Mother test score:"+topFamily.mother.getRank());
		
		try {
        	System.out.println("start result file");
        	String homePath = new File (".").getCanonicalPath();
			FileWriter fw = new FileWriter(homePath + "/trainingresult.csv",false);
			double[][] result = topFamily.getOutputResult();
			double[][] data = World.resultSet;
			int width = result[0].length;
			for(int i=0; i < result.length; i++){
				String row = "";
				for(int j=0; j < width; j++){
					row += data[i][j];
					if(j+1 < width){
						row += ",";
					}
				}
				row += ",";
				for(int j=0; j < width; j++){
					row += result[i][j];
					if(j+1 < width){
						row += ",";
					}
				}
				fw.write(row+"\n");
			}
			fw.close();
			System.out.println("Done saving result file");
        } catch (IOException e) {
        	System.out.println("error in saving result file");
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	public static double interpretOutputToScore(double[][] outputResult){
		double[] money = new double[outputResult[0].length];
		for(int i = 0;i<money.length;i++){
			money[i] = 10000;
		}
		int[] securities = new int[outputResult[0].length];
		double[] portfolio = new double[outputResult.length];
		double avgPortfolio = 0;
		double avgDelta = 0;
		double deviation = 0;
		double rank = 0;
		int trades = 0;
		if(World.warComparison){
			//interpret result for number of up days over number of down days
			//favors consistency
			//this.rank = 0;
		} else {
			//interpret result for total profit
			//favors risk
			for(int i=0;i<outputResult.length;i++){
				portfolio[i] = 0;
				for(int j=0;j<outputResult[i].length;j++){
					double action = outputResult[i][j];
					if(action > 1){
						action = 1;
					} else if(action < -1){
						action = -1;
					}
					if(action > 0){
						//buy securities
						double moneyDesired = money[j]*action-5;
						int shares = (int)Math.floor(moneyDesired/World.resultSet[i][j]);
						double moneyNeeded = shares*World.resultSet[i][j]+5;
						if(shares > 0){
							money[j] -= moneyNeeded;
							securities[j] += shares;
							trades++;
						}
					} else if(action < 0){
						//sell securities
						int sharesDesired = (int)Math.floor(securities[j]*action*-1);
						double moneyProduced = sharesDesired * World.resultSet[i][j] - 5;
						if(moneyProduced > 0){
							securities[j] -= sharesDesired;
							money[j] += moneyProduced;
							trades++;
						}
					}
					portfolio[i] += World.resultSet[i][j]*securities[j] + money[j];					
				}
				
				avgPortfolio += portfolio[i];
				
			}
			avgPortfolio /= portfolio.length;//finish the averaging process
			avgDelta = (portfolio[portfolio.length-1]-portfolio[0])/(portfolio.length-1);//=average(deltas)
			
			double trend = avgPortfolio - (portfolio[portfolio.length-1]-portfolio[0])/2;
			for(int i=0; i<portfolio.length; i++){
				deviation += Math.abs(portfolio[i]-trend);
				trend += avgDelta;
			}
			deviation /= portfolio.length;
			rank = portfolio[portfolio.length-1]-portfolio[0] - 2*deviation;
			/*
			int lastRecord = outputResult.length - 1;
			int width = outputResult[0].length;
			for(int j = 0; j<width; j++){
				rank += World.resultSet[lastRecord][j]*securities[j] + money[j];
			}*/
		}
		if(trades == 0){
			rank = 0;
		}
		return rank;
	}

	public class Family implements Phenotype, Comparable<Family>{
		Entity father;
		Entity mother;
		ArrayList<Entity> children;
		private double familyRank = Double.NaN;
		int[] ancestryForChildren;
		int[] sortedAncestory;//sorted ascending, go backwards for recent entity
		private double[][] outputResult;
		
		public Family(){
			this.ancestryForChildren = new int[0];
			this.sortedAncestory = new int[0];
			this.children = new ArrayList<Entity>();
		}
		
		public Family(Entity father, Entity mother){
			this.father = father;
			this.mother = mother;
			this.children = new ArrayList<Entity>();
			this.setAncestryForChildren();
			this.getRank();
		}
		
		public void adopt(Entity e){
			e.family = this;
			this.children.add(e);			
		}
		
		public void deleteOutputResult(){
			this.outputResult = null;
		}
		
		public double[][] getOutputResult(){
			if(this.outputResult == null){
				double[][] output1 = this.father.nnet.getOutputResult();
				double[][] output2 = this.mother.nnet.getOutputResult();
				double[][] combined = new double[output1.length][];
				int height = output1.length;
				int width = output1[0].length;
				for(int i=0; i<height; i++){
					combined[i] = new double[width];
					for(int j=0; j<width; j++){
						combined[i][j] = (output1[i][j]+output2[i][j])/2;
					}
				}
				this.outputResult = combined;
			}
			return this.outputResult;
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
			int motherCount = 0;
			int fatherCount = 0;
			int i = 2;
			while(i < arrayLength){
				if(motherCount < motherLength){
					ancestry[i] = this.mother.family.ancestryForChildren[motherCount];
					i++;
					motherCount++;
					ancestry[i] = this.mother.family.ancestryForChildren[motherCount];
					i++;
					motherCount++;
				}
				if(fatherCount < fatherLength){
					ancestry[i] = this.father.family.ancestryForChildren[fatherCount];
					i++;
					fatherCount++;
					ancestry[i] = this.father.family.ancestryForChildren[fatherCount];
					i++;
					fatherCount++;
				}
			}
			this.ancestryForChildren = ancestry;
			this.sortedAncestory = Arrays.copyOf(ancestry, ancestry.length);
			Arrays.sort(this.sortedAncestory);
		}
		
		//returns for descending order
		public int compareTo(Family e){
			int compare = 0;
			if(!World.warComparison){
				if(e.getRank() > this.getRank()){
					compare = 1;
				} else if(e.getRank() < this.getRank()){
					compare = -1;
				}
			}
			
			return compare;
		}
		
		public void deleteRank(){
			this.familyRank = Double.NaN;
		}
		
		public double getRank(){
			if(Double.isNaN(this.familyRank)){
				this.familyRank = World.interpretOutputToScore(this.getOutputResult());
			}
			return this.familyRank;
		}
		
		public boolean isAlive(){
			boolean alive = false;
			if(this.father.alive || this.mother.alive){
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
		
		//parents die prematurely of grief for not enough live children in a certain time period
		//or naturally via reaching descendant limit
		public void analyzeForDeath(){
			
		}
		
		//TODO add ability for higher ranking families to breed more than once per turn
		public void addToDatingPool(DatingPool dp){
			Collections.sort(this.families);
			System.out.println(this.families.get(0).getRank());
			Iterator<Family> i = this.families.iterator();
			int deathTracker = 0;
			while(i.hasNext()){
				Family f = i.next();
				if(f.father.alive && f.mother.alive){
					Entity child = f.breed();
					//trigger great grandparents death
					Entity father = child.family.father;
					Entity mother = child.family.mother;
					if(father != null){
						Entity grandFather1 = father.family.father;
						Entity grandMother1 = father.family.mother;
						if(grandFather1 != null){
							Entity greatFather1 = grandFather1.family.father;
							if(greatFather1 != null){
								greatFather1.alive = false;
								grandFather1.family.mother.alive = false;
							}
							Entity greatFather2 = grandMother1.family.father;
							if(greatFather2 != null){
								greatFather2.alive = false;
								grandMother1.family.mother.alive = false;
							}
						}
						Entity grandFather2 = mother.family.father;
						Entity grandMother2 = mother.family.mother;
						if(grandFather2 != null){
							Entity greatFather3 = grandFather2.family.father;
							if(greatFather3 != null){
								greatFather3.alive = false;
								grandFather2.family.mother.alive = false;
							}
							Entity greatFather4 = grandMother2.family.father;
							if(greatFather4 != null){
								greatFather4.alive = false;
								grandMother2.family.mother.alive = false;
							}
						}
					}
					dp.admitEntity(child);
				} else {
					deathTracker++;
				}
			}
			
			if(this.families.size() > World.maxFamilyPoolSize){
				for(int j=this.families.size()-1;j > World.maxFamilyPoolSize*0.75; j--){
					Family f = this.families.get(j);
					f.father.alive = false;
					f.mother.alive = false;
				}
			}
			if(deathTracker > World.maxFamilyPoolSize/3){
				this.removeDeadFamilies();
			}
		}
		
		public void removeDeadFamilies(){
			int testCount = 0;
			Iterator<Family> i = this.families.iterator();
			while(i.hasNext()){
				Family f = i.next();
				if(!f.isAlive()){
					f.father.gc();
					f.father = null;
					f.mother.gc();
					f.mother = null;
					f.children.clear();
					f.outputResult = null;
					i.remove();
					testCount++;
				}
			}
			System.gc();
			System.out.println("removed "+testCount+" families");
		}
	}
	
	public class DatingEntity implements Comparable<DatingEntity>{
		Entity entity;
		DatingEntity candidate;
		double combinedScore;
		boolean candidateRelated;
		int datingYear = 0;
		
		public DatingEntity(Entity e){
			this.entity = e;
		}
		
		public int compareTo(DatingEntity e){
			int compare = 0;
			if(!World.warComparison){
				if(e.entity.getRank() > this.entity.getRank()){
					compare = 1;
				} else if(e.entity.getRank() < this.entity.getRank()){
					compare = -1;
				}
			}
			
			return compare;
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

		//solve phenotype with each output averaged
		public double getCombinedRank(DatingEntity e){
			double[][] output1 = this.entity.nnet.getOutputResult();
			double[][] output2 = e.entity.nnet.getOutputResult();
			double[][] combined = new double[output1.length][];
			int height = output1.length;
			int width = output1[0].length;
			for(int i=0; i<height; i++){
				combined[i] = new double[width];
				for(int j=0; j<width; j++){
					combined[i][j] = (output1[i][j]+output2[i][j])/2;
				}
			}
			return World.interpretOutputToScore(combined);
		}
	}
	
	public class DatingPool {
		ArrayList<DatingEntity> singles;
		public DatingPool() {
			this.singles = new ArrayList<DatingEntity>();
		}		
		
		public void admitEntity(Entity e){
			e.dating = true;
			DatingEntity de = new DatingEntity(e);
			this.singles.add(de);
		}
		
		//TODO singles die if single for too long
		public void analyzeForDeath(){
			//done in addToFamilyPool for now
		}
				
		public void addToFamilyPool(FamilyPool fp){
			Collections.sort(this.singles);
			//trim dating pool down to max size, similar to miscarriages 
			//for singles who don't measure up immediately, give parents 10 more chances
			int datingPoolSize = (int)(World.maxFamilyPoolSize*0.75);
			if(this.singles.size() > datingPoolSize){
				int loop = this.singles.size() - datingPoolSize;
				for(int j=0;j < loop; j++){
					DatingEntity e = this.singles.remove(this.singles.size()-1);
					e.candidate = null;
					Entity oldEntity = e.entity;
					e.entity = null;
					oldEntity.alive = false;
					oldEntity.family.children.remove(oldEntity);
					if(e.datingYear == 0){
						//give parents 10 more chances
						for(int i=0; i<10; i++){
							Entity newE = oldEntity.family.breed();
							if(newE.getRank() > (oldEntity.getRank()*1.05)){
								e.entity = newE;
								newE.dating = true;
								this.singles.add(0, e);
								break;
							} else {
								newE.alive = false;
								newE.family.children.remove(newE);
								newE.gc();
							}
						}
					}
					oldEntity.gc();
					
				}
				Collections.sort(this.singles);
			}
			this.matchDates();
			Iterator<DatingEntity> i = this.singles.iterator();
			while(i.hasNext()){
				DatingEntity e = i.next();
				if(e.entity.married){
					i.remove();
				} else if(!e.entity.dating){
					Family f = new Family(e.entity,e.candidate.entity);
					fp.admitFamily(f);
					e.entity.married = true;
					e.candidate.entity.married = true;
					i.remove();
				} else if(e.datingYear >= 5){
					//death
					e.candidate = null;
					e.entity.alive = false;
					e.entity.family.children.remove(e.entity);
					e.entity.gc();
					i.remove();
				}
			}
		}
		
		//alpha entity to find match, return pairing as Family
		//TODO add ability to not marry off all singles, alpha selection to go one-third through the list
		public void matchDates(){
			int maxMarriageMatches = (int)Math.ceil(this.singles.size()*0.33);//marry off 66% of singles population
			int marriageCount = 0;
			for(int x=0; x < this.singles.size();x++){
				DatingEntity alpha = this.singles.get(x);
				if(alpha.entity.dating == false){
					continue;
				}
				if(marriageCount >= maxMarriageMatches){
					alpha.datingYear++;
					continue;
				}
				alpha.entity.dating = false;
				alpha.candidate = null;
				alpha.combinedScore = Double.NaN;
				int datingCount = 0;
				//go down the singles list, top ranked first, skipping related entities, at most 19 non-related dates
				for(int y=x+1; y < this.singles.size() && datingCount < 20; y++){
					DatingEntity theDate = this.singles.get(y);
					if(theDate.entity.dating == false){
						continue;
					}
					boolean related = false;
					if(theDate.entity.birthday > alpha.entity.birthday){
						related = theDate.hasCommonAncestry(alpha);
					} else {
						related = alpha.hasCommonAncestry(theDate);
					}
					if(related){
						if(datingCount == 0){
							//if no candidate found, default to first related one
							alpha.candidateRelated = true;
							alpha.candidate = theDate;
							alpha.combinedScore = alpha.getCombinedRank(theDate);
							datingCount++;
						}
						continue;
					}
					double rank = alpha.getCombinedRank(theDate);
					if(Double.isNaN(alpha.combinedScore) || rank > alpha.combinedScore || alpha.candidateRelated == true){
						//TODO only allow acceptable rank scores which would allow an entity to wait for another round of dating
						alpha.candidateRelated = false;
						alpha.candidate = theDate;
						alpha.combinedScore = rank;
					}
					datingCount++;					
				}
				if(alpha.candidate != null){
					alpha.candidate.entity.dating = false;
					alpha.candidate.combinedScore = alpha.combinedScore;
					alpha.candidate.candidate = alpha;
					marriageCount++;
				} else {
					alpha.entity.dating = true;
					alpha.candidate = null;
				}
			}
		}
	}
	
	public class Entity implements Comparable<Entity>, Phenotype{
		Genotype genes;
		NeuralNet nnet;
		private double rank = Double.NaN;
		boolean alive;
		boolean dating;
		boolean married;
		int birthday;
		Family family;
		int[] ancestry;
		Family newFamily;
		
		//entity with no parents, random genetics
		public Entity(){
			this.genes = new Genotype();
			this.nnet = new NeuralNet(this.genes);
			this.alive = true;
			this.birthday = World.time++;
			this.married = false;
		}
		
		//new entity with genes provided via breeding
		public Entity(Genotype genes){
			this.genes = genes;
			this.nnet = new NeuralNet(this.genes);
			this.alive = true;
			this.birthday = World.time++;
			this.married = false;
		}
		
		//new entity based off of skewing an existing genotype
		public Entity(Entity original, double temp){
			this.genes = new Genotype(original.genes,temp);
			this.nnet = new NeuralNet(this.genes);
			this.alive = true;
			this.birthday = World.time++;
			this.married = false;
		}
		
		public void gc(){
			this.genes = null;
			this.nnet = null;
			this.family = null;
			this.ancestry = null;
			this.newFamily = null;
		}
		
		//returns for descending order
		public int compareTo(Entity e){
			int compare = 0;
			if(e.getRank() > this.getRank()){
				compare = 1;
			} else if(e.getRank() < this.getRank()){
				compare = -1;
			}			
			return compare;
		}
		
		public void deleteRank(){
			this.rank = Double.NaN;
		}
		
		//world needs to clear all ranks upon war start and war end
		public double getRank(){
			if(Double.isNaN(this.rank)){
				this.rank = World.interpretOutputToScore(this.nnet.getOutputResult());
			}
			return this.rank;
		}
				
		public Entity breed(Entity mate){
			Genotype newGenes = new Genotype(mate.genes, this.genes);
			Entity child = new Entity(newGenes);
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
		
		public class NeuralNet {
			ArrayList<Node> nodeList;
			private int pattern;//current pattern number input nodes are pointing to in dataSet
			//double outputInterpretation;
			//boolean record = false;//end node to reference to start recording
			//private double[][] recordResult;
			private double[][] dataSet;//local so data can be switched at will with World collections
			//private double[][] resultSet;
			private int trainingLength;//number of patterns to train with
			private int testLength;//number of patterns to test with
			private int outputLength;
			//private boolean inTest;
			
			private double[][] outputResult;//outputs will be percentages to buy or sell securities, also used to merge with partner results to interpret family rank
			
			public NeuralNet(Genotype genes){
				this.nodeList = new ArrayList<Node>();
				
				//add inputs
				for(int i=0; i<World.dataSet[0].length; i++){
					this.nodeList.add(new InputNode(this, i));
				}
				
				//add hidden
				for(int i=0; i<genes.father.size()-World.outputLength; i++){
					this.nodeList.add(new HiddenNode(this, genes.father.get(i),genes.mother.get(i)));
				}
				//add output
				int j=0;
				for(int i=genes.father.size()-World.outputLength; i<genes.father.size(); i++){
					this.nodeList.add(new OutputNode(this, genes.father.get(i),genes.mother.get(i),j));
					j++;
				}
				this.outputLength = j;
			}
						
			public void deleteOutputResult(){
				this.outputResult = null;
			}
			
			public double[][] getOutputResult(){
				if(this.outputResult == null){
					this.run();
				}
				return this.outputResult;
			}
			
			private void run(){
				this.run(World.dataSet);
			}
			
			private void run(double[][] dataSet){
				this.dataSet = dataSet;
				this.trainingLength = this.dataSet.length;
				this.testLength = 0;//user whole data set for now... incremental training to maybe come later
				//this.inTest = false;
				this.outputResult = new double[this.trainingLength + this.testLength][];
				//reset outputs to 0
				for(int i=0; i<this.nodeList.size(); i++){
					this.nodeList.get(i).output = 0;
					this.nodeList.get(i).avg = 0;
					this.nodeList.get(i).dev = 1;
					if(this.nodeList.get(i).hasBuffer){
						OutputNode oNode = (OutputNode)this.nodeList.get(i);
						oNode.bufferOutput = 0;
					}
				}
				//then initialize internal standardization amount
				for(int i=0;i<7;i++){
					this.pattern = i;
					for(int j=0;j<this.nodeList.size();j++){
						this.nodeList.get(j).feedforward();
					}
				}
				//finally start output with 0 again
				for(int i=0; i<this.nodeList.size(); i++){
					this.nodeList.get(i).output = 0;
					if(this.nodeList.get(i).hasBuffer){
						OutputNode oNode = (OutputNode)this.nodeList.get(i);
						oNode.bufferOutput = 0;
					}
				}
				//run the network
				this.outputResult = new double[this.trainingLength + this.testLength][];
				for(int i=0;i<(this.trainingLength + this.testLength);i++){
					this.pattern = i;
					if(i >= this.trainingLength){
						//this.inTest = true;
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
				double bufferOutput;
				int order;
				int trigger=0;
				boolean triggerOn = false;
				double prevValue = 0;
								
				public OutputNode(NeuralNet n, ArrayList<Double> father, ArrayList<Double> mother, int order){
					this.nnet = n;
					this.order = order;
					wts = new double[father.size()];
					for(int i=0; i<father.size(); i++){
						wts[i] = father.get(i)+mother.get(i);
					}
					this.hasBuffer = true;
				}
				
				public double getBufferedOutput(){
					return this.bufferOutput;
				}
				
				public void feedforward(){
					//buffered output will allow all output nodes to be on the same level
					this.bufferOutput = this.output;
					double sum = this.wts[0];
					boolean getBuffer = true;
					for(int i=0; i<this.nnet.nodeList.size(); i++){
						if(this.nnet.nodeList.get(i).hasBuffer){
							OutputNode oNode = (OutputNode) this.nnet.nodeList.get(i);
							if(getBuffer && oNode.equals(this)){
								getBuffer = false;
							}
							if(getBuffer){
								sum += this.wts[i+1] * oNode.getBufferedOutput();
							} else {
								sum += this.wts[i+1] * this.nnet.nodeList.get(i).getOutput();
							}
						} else {
							sum += this.wts[i+1] * this.nnet.nodeList.get(i).getOutput();
						}
					}
					//double result = sum;
					double result = Math.tanh(sum);
					/*
					if(this.nnet.pattern == 0){
						triggerOn = false;
						trigger = 0;
						prevValue = 0;
					}
					if(result > 1){
						if(triggerOn){
							result = 0;
						} else {
							if(prevValue == -1 || prevValue == 0){
								result = 1;
								prevValue = 1;
								triggerOn = true;
							} else {
								result = 0;
							}
						}
					} else if(result < -1){
						if(triggerOn){
							result = 0;
						} else {
							if(prevValue == 1 || prevValue == 0){
								result = -1;
								prevValue = -1;
								triggerOn = true;
							} else {
								result = 0;
							}
						}
					}
					
					if(triggerOn){
						if(trigger > 4){
							triggerOn = false;
							trigger = 0;
						} else {
							trigger++;
						}
					}*/
					
					this.output = this.standardize(result);
					
					//first output node is responsible for initializing the array row.
					if(this.order == 0){
						this.nnet.outputResult[this.nnet.pattern] = new double[this.nnet.outputLength];
					}
					int temp = (int)(result*1000);
					result = temp/1000;
					
					this.nnet.outputResult[this.nnet.pattern][this.order] = result;
				}
			}
			
			public abstract class Node{
				public double avg;
				public double dev;
				public double output;
				public boolean hasBuffer = false;
				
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