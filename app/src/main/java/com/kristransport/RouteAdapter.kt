package com.kristransport

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * RouteAdapter - Displays list of routes in RecyclerView
 */
class RouteAdapter(
    private var routes: List<RouteInfo>,
    private val onFavoriteClick: (String) -> Unit,
    private val onExpandClick: (String) -> Unit,
    private val onBookClick: (String) -> Unit,
    private val favoriteIds: Set<String> = emptySet()
) : RecyclerView.Adapter<RouteAdapter.RouteViewHolder>() {

    private var expandedRouteId: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_route_card, parent, false)
        return RouteViewHolder(view, onFavoriteClick, onExpandClick, onBookClick, this)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        val route = routes[position]
        val isFavorite = favoriteIds.contains(route.id)
        val isExpanded = expandedRouteId == route.id

        holder.bind(route, isFavorite, isExpanded)
    }

    override fun getItemCount(): Int = routes.size

    fun updateRoutes(newRoutes: List<RouteInfo>) {
        routes = newRoutes
        notifyDataSetChanged()
    }

    fun updateFavorites(favorites: Set<String>) {
        notifyDataSetChanged()
    }

    inner class RouteViewHolder(
        itemView: View,
        private val onFavoriteClick: (String) -> Unit,
        private val onExpandClick: (String) -> Unit,
        private val onBookClick: (String) -> Unit,
        private val adapter: RouteAdapter
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvRouteNumber: TextView = itemView.findViewById(R.id.tv_route_number)
        private val tvRouteName: TextView = itemView.findViewById(R.id.tv_route_name)
        private val tvRating: TextView = itemView.findViewById(R.id.tv_rating)
        private val tvAvailable: TextView = itemView.findViewById(R.id.tv_available)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_time)
        private val tvFare: TextView = itemView.findViewById(R.id.tv_fare)
        private val ivFavorite: ImageView = itemView.findViewById(R.id.iv_favorite)
        private val ivExpand: ImageView = itemView.findViewById(R.id.iv_expand)
        private val expandedDetails: FrameLayout = itemView.findViewById(R.id.expanded_details)
        private val tvCarbon: TextView = itemView.findViewById(R.id.tv_carbon)
        private val tvType: TextView = itemView.findViewById(R.id.tv_type)
        private val btnBookNow: Button = itemView.findViewById(R.id.btn_book_now)

        fun bind(route: RouteInfo, isFavorite: Boolean, isExpanded: Boolean) {
            // Set route info
            tvRouteNumber.text = route.number
            tvRouteName.text = route.name
            tvRating.text = route.rating.toString()
            tvAvailable.text = "${route.available} av"
            tvTime.text = route.time
            tvFare.text = "₱${route.fare}"

            // Set favorite icon
            ivFavorite.setImageResource(
                if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline
            )

            // Set expand/collapse icon and visibility
            ivExpand.setImageResource(
                if (isExpanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more
            )
            expandedDetails.visibility = if (isExpanded) View.VISIBLE else View.GONE

            // Set expanded details
            tvCarbon.text = "${route.carbon}kg CO₂"
            tvType.text = if (route.isEJeep) "E-Jeep ⚡" else "Standard"

            // Handle clicks
            itemView.setOnClickListener {
                adapter.expandedRouteId = if (adapter.expandedRouteId == route.id) null else route.id
                onExpandClick(route.id)
                notifyItemChanged(adapterPosition)
            }

            ivFavorite.setOnClickListener {
                onFavoriteClick(route.id)
            }

            btnBookNow.setOnClickListener {
                onBookClick(route.id)
            }
        }
    }
}