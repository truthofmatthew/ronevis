package fragments.tool;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import androidx.annotation.NonNull;

import com.yalantis.ucrop.UCrop;

import mt.karimi.ronevis.R;

public class CropConfig {
    public static final int REQUEST_SELECT_PICTURE = 0x01;

    // GET_CONTENT hands back a URI with a read grant, so no storage permission is needed on any Android version.
    public static void pickFromGallery(Activity activity) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        activity.startActivityForResult(Intent.createChooser(
                intent,
                activity.getResources().getString(R.string.label_select_picture)),
                REQUEST_SELECT_PICTURE);
    }

    public static void startCropActivity(@NonNull Uri uri, Activity activity, Uri mDestinationUri) {
        // uCrop fails with "file not found" if the output folder (ronevis/.temp) doesn't exist yet.
        new java.io.File(mDestinationUri.getPath()).getParentFile().mkdirs();
        UCrop uCrop = UCrop.of(uri, mDestinationUri);
        uCrop = CropConfig.basisConfig(uCrop);
        uCrop = CropConfig.advancedConfig(uCrop);
        uCrop.start(activity);
    }

    private static UCrop basisConfig(@NonNull UCrop uCrop) {
        switch (2) {
            case 0:
                uCrop = uCrop.useSourceImageAspectRatio();
                break;
            case 1:
                uCrop = uCrop.withAspectRatio(1, 1);
                break;
            case 2:
                // do nothing
                break;
            default:
                break;
        }
        return uCrop;
    }

    private static UCrop advancedConfig(@NonNull UCrop uCrop) {
        UCrop.Options options = new UCrop.Options();
//        options.setCompressionFormat(Bitmap.CompressFormat.PNG);
//        options.setCompressionQuality(100);
//        options.setAllowedGestures(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.SCALE);
        options.setFreeStyleCropEnabled(true);


		   /*
        If you want to configure how gestures work for all UCropActivity tabs
        options.setAllowedGestures(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.ALL);
        * */

        /*
        This sets max size for bitmap that will be decoded from source Uri.
        More size - more memory allocation, default implementation uses screen diagonal.
        options.setMaxBitmapSize(640);
        * */
//        options.setMaxScaleMultiplier(5);
        options.setImageToCropBoundsAnimDuration(500);
//        options.setDimmedLayerColor(Color.CYAN);
//        options.setCircleDimmedLayer(true);
//        options.setShowCropFrame(false);
//        options.setCropGridStrokeWidth(20);
//        options.setCropGridColor(Color.GREEN);
//        options.setCropGridColumnCount(2);
//        options.setCropGridRowCount(1);
        // Color palette
//        options.setToolbarColor(Util.getColorWrapper(R.color.bg_tools));
//        options.setStatusBarColor(Util.getColorWrapper(R.color.colorGreyUltraDarkest));
//        options.setActiveWidgetColor(Util.getColorWrapper(R.color.colorWhite));
//		options.setToolbarWidgetColor(Util.getColorWrapper(R.color.colorWhite));
        return uCrop.withOptions(options);
    }
}
