package fragments.db.dl;

import android.content.Context;

import java.util.List;

import mt.karimi.ronevis.ApplicationLoader;
import mt.karimi.ronevis.R;

/**
 * Created by mt.karimi on 15-4-19.
 * if you decompiled my application for any reason
 * let me know and we can be friend :)
 * email me at mtk.irib@gmail.com
 */
public class FilesDBManager {
    private static FilesDBManager sDataBaseManager;
    private FilesInfoDao mThreadInfoDao;

    public FilesDBManager(Context context) {
        mThreadInfoDao = new FilesInfoDao(context);
    }

    public static FilesDBManager getInstance(Context context) {
        if (sDataBaseManager == null) {
            sDataBaseManager = new FilesDBManager(context);
        }
        return sDataBaseManager;
    }

    public synchronized void insert(FilesInfo threadInfo) {
        mThreadInfoDao.insert(threadInfo);
    }

    public synchronized void delete(String subcat) {
        mThreadInfoDao.delete(subcat);
    }
//    public synchronized void update(String tag, int threadId, long finished) {
//        mThreadInfoDao.update(tag, threadId, finished);
//    }

    public FilesInfo getThreadInfos(String subcat) {
        return mThreadInfoDao.getThreadInfos(subcat);
    }

    public List<FilesInfo> getTypeInfos(String type) {
        return mThreadInfoDao.getTypeInfos(type);
    }

    public boolean exists(String subcat) {
        return mThreadInfoDao.exists(subcat);
    }

    // Packs from older versions (or wiped storage) leave records with no files: the store then shows them as
    // installed, so they can't be downloaded again, and the editor shows empty tabs. Drop those records.
    public synchronized void pruneMissing() {
        for (String type : new String[]{"font", "background", "sticker"}) {
            for (FilesInfo info : getTypeInfos(type)) {
                if (!hasFiles(info)) delete(info.getSubcat());
            }
        }
    }

    private static boolean hasFiles(FilesInfo info) {
        int folder;
        if ("background".equals(info.getType())) folder = R.string.ronevisPathBackGroundsImg;
        else if ("sticker".equals(info.getType())) folder = R.string.ronevisPathStickers;
        else if ("en".equals(info.getMaincat())) folder = R.string.ronevisPathFontsEn;
        else folder = R.string.ronevisPathFontsFa;
        ApplicationLoader app = ApplicationLoader.appInstance();
        String[] names = app.storage.getFile(app.getString(folder)).list();
        if (names == null) return false;
        for (String name : names) {
            if (name.startsWith(info.getSubcat() + "_")) return true;
        }
        return false;
    }
}
