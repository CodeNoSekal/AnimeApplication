package com.dmitry.yume.data.repository

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.dmitry.yume.data.response.AnimeResponse
import com.dmitry.yume.data.response.toDomain
import com.dmitry.yume.domain.models.Anime
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class AnimePagingSource (
    private val loadPage: suspend (page: Int) -> AnimeResponse
) : PagingSource<Int, Anime>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Anime> {
        return try {
            val currentPage = params.key ?: 1

            val response = loadPage(currentPage)

            val anime = response.items.map { animeData ->
                animeData.toDomain()
            }

            LoadResult.Page(
                data = anime,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (currentPage >= response.meta.totalPages) null else currentPage + 1
            )
        } catch (e: IOException) {
            Log.e("AnimePagingSource", "Page load failed: network", e)
            LoadResult.Error(e)
        } catch (e: HttpException) {
            Log.e("AnimePagingSource", "Page load failed (HTTP ${e.code()})", e)
            LoadResult.Error(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("AnimePagingSource", "Page load failed: unexpected", e)
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Anime>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val page = state.closestPageToPosition(anchorPosition)

            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }

}

sealed class PagingType {
    object Basic : PagingType()
    object Favorite : PagingType()
    object Status : PagingType()
}
