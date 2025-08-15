package ga;

import java.io.*;

public class ReadInput {
    public double[][] input;
    public double[][] testInput;
    public double[][] allInput;
    public double[][] output;
    public double[][] testOutput;
    public double[][] allOutput;
    public int outputLength;
    
    private static BufferedReader stdin = new BufferedReader( 
            new InputStreamReader( System.in ) );

    public ReadInput(String source)
    {
        String line = "";
        java.io.File file = new java.io.File(source);

        int height = 0;
        int width = 0;
        
        try{
        	// Create a BufferedReader from the file
            java.io.BufferedReader sr = new java.io.BufferedReader(
                new java.io.FileReader( file ) );
            
        while ((line = sr.readLine()) != null)
        {
            height++;
            width = line.split(";|,").length;
        }

        sr.close();

        System.out.println("Pattern number: " + height + " ,Total columns: " + width);
        System.out.println("How many of the last columns for output? ");
        this.outputLength = Integer.parseInt(stdin.readLine());
        
        int inputColumns = width - this.outputLength;
        int goalColumns = this.outputLength;

        System.out.print("Test Rows: ");
        int testRows = Integer.parseInt(stdin.readLine());
        int trainingRows = height - testRows;

        System.out.println("Training Rows: " + trainingRows);

        input = new double[trainingRows][];
        testInput = new double[testRows][];
        allInput = new double[height][];
        output = new double[trainingRows][];
        testOutput = new double[testRows][];
        allOutput = new double[height][];

        sr = new java.io.BufferedReader(new java.io.FileReader( file ) );

        int count = 0;
        int count2 = 0;

        while ((line = sr.readLine()) != null)
        {
            String[] sa = line.split(";|,");

            if (count < trainingRows)
            {
                input[count] = new double[inputColumns];
                for (int i = 0; i < inputColumns; i++)
                {
                    input[count][i] = Double.parseDouble(sa[i]);
                }
                
                output[count] = new double[goalColumns];
                for (int i = (sa.length - goalColumns); i < sa.length; i++)
                {
                    output[count][i - sa.length + goalColumns] = Double.parseDouble(sa[i]);
                }
            }
            else
            {
                testInput[count2] = new double[inputColumns];
                for (int i = 0; i < inputColumns; i++)
                {
                    testInput[count2][i] = Double.parseDouble(sa[i]);
                }

                testOutput[count2] = new double[goalColumns];
                for (int i = (sa.length - goalColumns); i < sa.length; i++)
                {
                    testOutput[count2][i - sa.length + goalColumns] = Double.parseDouble(sa[i]);
                }
                count2++;
            }

            allInput[count] = new double[inputColumns];
            for (int i = 0; i < inputColumns; i++)
            {
                allInput[count][i] = Double.parseDouble(sa[i]);
            }

            allOutput[count] = new double[goalColumns];
            for (int i = (sa.length - goalColumns); i < sa.length; i++)
            {
                allOutput[count][i - sa.length + goalColumns] = Double.parseDouble(sa[i]);
            }
            count++;
        }

        sr.close();
        } catch (Exception FileNotFoundException){
        	System.out.println("File not found.");
        } finally{}
    }
    public static void main(String[] args){
    	try {
			String homePath = new File (".").getCanonicalPath();
			new ReadInput(homePath+"/"+"gdx.csv");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
}
