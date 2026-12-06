/*
 * Purpose: Configures Angular Router paths for Dashboard, Categories, Products, Customers, and Orders.
 * Works with: app.config.ts, shared/navbar/navbar.html, and all pages/* components.
 */
import { Routes } from '@angular/router';
import { CategoryDetail } from './pages/categories/category-detail/category-detail';
import { CategoryForm } from './pages/categories/category-form/category-form';
import { CategoryList } from './pages/categories/category-list/category-list';
import { CustomerDetail } from './pages/customers/customer-detail/customer-detail';
import { CustomerForm } from './pages/customers/customer-form/customer-form';
import { CustomerList } from './pages/customers/customer-list/customer-list';
import { Dashboard } from './pages/dashboard/dashboard';
import { OrderCreate } from './pages/orders/order-create/order-create';
import { OrderDetail } from './pages/orders/order-detail/order-detail';
import { OrderList } from './pages/orders/order-list/order-list';
import { ProductDetail } from './pages/products/product-detail/product-detail';
import { ProductForm } from './pages/products/product-form/product-form';
import { ProductList } from './pages/products/product-list/product-list';

export const routes: Routes = [
  { path: '', component: Dashboard },
  { path: 'categories', component: CategoryList },
  { path: 'categories/new', component: CategoryForm },
  { path: 'categories/:id', component: CategoryDetail },
  { path: 'categories/:id/edit', component: CategoryForm },
  { path: 'products', component: ProductList },
  { path: 'products/new', component: ProductForm },
  { path: 'products/:id', component: ProductDetail },
  { path: 'products/:id/edit', component: ProductForm },
  { path: 'customers', component: CustomerList },
  { path: 'customers/new', component: CustomerForm },
  { path: 'customers/:id', component: CustomerDetail },
  { path: 'customers/:id/edit', component: CustomerForm },
  { path: 'orders', component: OrderList },
  { path: 'orders/new', component: OrderCreate },
  { path: 'orders/:id', component: OrderDetail },
  { path: '**', redirectTo: '' }
];
