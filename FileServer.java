import java.io.*;
import java.net.*;

public class FileServer {
    private static final int PORT = 3000;
    private static final String SAVE_DIR = "./received/";

    public static void main(String[] args) {
        new File(SAVE_DIR).mkdir();

        System.out.println("File transfer server started on port" + PORT);
        System.out.println("Waiting..........\n");

        try (ServerSocket serverSocket = new ServerSocket(PORT)){
            while(true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: "+ clientSocket.getInetAddress());

                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream())){
            
            String filename = dis.readUTF();
            System.out.println("Receiving file: "+ filename);

            int filesize = dis.readInt();
            System.out.println("File size: "+ filesize+"bytes");
            
            File file = new File(SAVE_DIR + filename);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                long totalRead = 0;

                while(totalRead < filesize && (bytesRead = dis.read(buffer)) != -1) {
                    fos.write(buffer,0,bytesRead);
                    totalRead += bytesRead;

                    int progress = (int) ((totalRead*100)/filesize);
                    System.out.print("\rProgress: "+progress+"%");
                }
                System.out.println("\nFile received successfully: "+file.getAbsolutePath());
            }
            dos.writeUTF("SUCCESS");
        } catch (IOException e) {
            System.err.println("Error handling client: "+e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}