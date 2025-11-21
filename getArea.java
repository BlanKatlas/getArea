
/*

地図の特定の色の面積を計算します。

簡易的な作成者の検査では平均誤差は+0.17％でした。ただし、高緯度地方は過少になるようです。


使用法

java getArea map 7200 4000 0 90 360 -90 6371 0xffe900ff

引数０　使用する地図のファイル名を指定してください。pngのみ。拡張子は不要です。例はmap.pngなので「map」
引数１　使用する地図の使用する横の大きさをピクセルで指定してください。例は7200ピクセル
引数２　使用する地図の使用する横の大きさをピクセルで指定してください。例は4000ピクセル
引数３　使用する地図の(0,0)地点の経度を指定してください。例は0度
引数４　使用する地図の(0,0)地点の緯度を指定してください。北を正、南を負とします。例は北緯90度
引数５　使用する地図の最も右下の地点（例では(7200,4000)）の経度を指定してください。例は360度
引数６　使用する地図の最も右下の地点（例では(7200,4000)）の緯度を指定してください。南緯90度＝-90
引数７　使用する地図の惑星の半径を指定してください。例は6371（地球の平均半径）
引数８　使用する地図のカウントする部分の色を指定してください。例は0xffe900ff（紫）

緯度経度を表す場合、ピクセルの左上の点を使います。
使用する地図の使用する部分の開始点は(0,0)で固定です。
色は使用する画像編集ソフトのスポイト機能のどこかに書いてあると思います。

使用プログラムはJavaなので実行にはJVMが必要です。


作成者　ブラン・カトラス


免責事項

本プログラムを使用したことによって生じたあらゆる損害から、作成者ブラン・カトラスは免責されるものとします。本条項に同意した者のみ使用を許可します。

改変は自由です。改変によって生じたあらゆる損害から、改変前の作成者ブラン・カトラスは免責されます。


*/
import java.io.*;
import java.awt.image.*;
import javax.imageio.*;

public class getArea {
	public static void main(String[] args) {
		
		String imputMap = args[0];                              // 入力地図
		int width  = Integer.parseInt(args[1]);                 // 使用範囲
		int height = Integer.parseInt(args[2]);                 // 使用範囲
		double startingLongitude = Double.parseDouble(args[3]); // 起点の経度
		double startingLatitude = Double.parseDouble(args[4]);  // 起点の緯度
		double endingLongitude = Double.parseDouble(args[5]);   // 終点の経度
		double endingLatitude = Double.parseDouble(args[6]);    // 終点の緯度
		int radius = Integer.parseInt(args[7]);                 // 惑星の半径
		long longColor = Long.decode(args[8]);                  // 色
		int color = (int)(longColor & 0xFFFFFFFFL); // 下位32ビットだけ取り出す
		
		double onePicLatitudeNS = Math.abs(startingLatitude - endingLatitude) /height ;
		double onePicLengthNS = 2 * Math.PI * radius * onePicLatitudeNS / 360;
		
		System.out.println("ver.001");

		try {
			BufferedImage readBuf=ImageIO.read(new File(imputMap + ".png"));

			if(readBuf.getWidth() < width){
				System.out.println("Error : width");
				throw new Exception();
			}
			if(readBuf.getHeight() < height){
				System.out.println("Error : height");
				throw new Exception();
			}

			System.out.println("imputMap = " + imputMap);
			System.out.println("width = " + width);
			System.out.println("height = " + height);
			System.out.println("startingLongitude = " + startingLongitude);
			System.out.println("startingLatitude = " + startingLatitude);
			System.out.println("endingLongitude = " + endingLongitude);
			System.out.println("endingLatitude = " + endingLatitude);
			System.out.println("radius = " + radius);
			String hex = String.format("0x%08X", color);
			System.out.println("color = " + hex);


			double area = 0;
			for(int picY=0;picY < height;picY++){
				for(int picX=0;picX < width;picX++){
					int targetColor = readBuf.getRGB(picX, picY);
					if(targetColor == color ) {
						double upperPosition = startingLatitude - onePicLatitudeNS * picY;
						double lowerPosition = startingLatitude - onePicLatitudeNS * (picY+1);
						double upperBase = 2 * Math.PI * radius * Math.cos(Math.PI*upperPosition/180) / width;
						double lowerBase = 2 * Math.PI * radius * Math.cos(Math.PI*lowerPosition/180) / width;
//						System.out.println("Position = " + upperPosition);
//						System.out.println("upperBase = " + upperBase);
//						System.out.println("lowerBase = " + lowerBase);
//						System.out.println("north=south = " + onePicLengthNS);
						
						double thisArea = (upperBase + lowerBase) * onePicLengthNS / 2;

//						System.out.println("thisArea = " + thisArea);
						area += thisArea;
					}
				}
			}
			System.out.println("area = " + area);
		}
		catch (Exception e) {
			e.printStackTrace();
		}

	}

}

